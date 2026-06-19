package org.lj.tails.service;

import org.lj.tails.mapper.ForumMapper;
import org.lj.tails.pojo.ForumBlockedKeyword;
import org.lj.tails.pojo.ForumModerationDecision;
import org.lj.tails.pojo.ForumModerationSettings;
import org.lj.tails.pojo.ForumNotification;
import org.lj.tails.pojo.ForumUserPermission;
import org.lj.tails.websocket.LeaveWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class ForumContentModerationService {

    private static final int SETTINGS_ID = 1;
    private static final int DEFAULT_THRESHOLD = 3;
    // 学员端被拦截时统一返回这个文案，前端直接展示 Result.msg。
    private static final String BLOCKED_MESSAGE = "该内容存在违规风险，请核对后重试，多次发送违规内容，将予以账号封禁！";
    private static final String AUTO_BAN_REASON = "多次违规发送违禁词，违反机构社区规定";
    private static final String PERMANENT_BAN_TEXT = "永久封禁";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ForumMapper forumMapper;

    @Autowired
    private LeaveWebSocketHandler leaveWebSocketHandler;

    private volatile boolean schemaReady = false;

    // 后台管理端分页查询拦截关键词，搜索时先 trim，避免空字符串误触发 like 查询。
    public Map<String, Object> listKeywords(String keyword, Integer page, Integer pageSize) {
        ensureSchema();
        int safePage = page == null || page < 1 ? 1 : page;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        int start = (safePage - 1) * safePageSize;

        StringBuilder whereSql = new StringBuilder(" where 1 = 1 ");
        List<Object> countParams = new ArrayList<>();
        String normalizedKeyword = normalizeText(keyword);
        if (normalizedKeyword != null) {
            whereSql.append(" and keyword like ? ");
            countParams.add("%" + normalizedKeyword + "%");
        }

        Integer total = jdbcTemplate.queryForObject(
                "select count(*) from forum_blocked_keyword" + whereSql,
                Integer.class,
                countParams.toArray()
        );

        List<Object> listParams = new ArrayList<>(countParams);
        listParams.add(start);
        listParams.add(safePageSize);
        List<ForumBlockedKeyword> list = jdbcTemplate.query(
                "select id, keyword, status, create_time as createTime, update_time as updateTime " +
                        "from forum_blocked_keyword" + whereSql + " order by status desc, update_time desc limit ?, ?",
                BeanPropertyRowMapper.newInstance(ForumBlockedKeyword.class),
                listParams.toArray()
        );

        Map<String, Object> result = new HashMap<>();
        result.put("total", total == null ? 0 : total);
        result.put("list", list);
        return result;
    }

    // 创建关键词前统一规范化内容，并通过唯一性校验避免同一个词重复配置。
    public ForumBlockedKeyword createKeyword(ForumBlockedKeyword blockedKeyword) {
        ensureSchema();
        String keyword = normalizeRequiredKeyword(blockedKeyword == null ? null : blockedKeyword.getKeyword());
        ensureKeywordUnique(keyword, null);
        int status = blockedKeyword != null && blockedKeyword.getStatus() != null && blockedKeyword.getStatus() == 0 ? 0 : 1;
        jdbcTemplate.update(
                "insert into forum_blocked_keyword(keyword, status, create_time, update_time) values(?, ?, now(), now())",
                keyword,
                status
        );
        Integer id = jdbcTemplate.queryForObject("select last_insert_id()", Integer.class);
        return getKeywordById(id);
    }

    // 更新时排除当前记录再做重复校验，允许只修改启用/停用状态。
    public ForumBlockedKeyword updateKeyword(Integer id, ForumBlockedKeyword blockedKeyword) {
        ensureSchema();
        ForumBlockedKeyword existing = getKeywordById(id);
        if (existing == null) {
            throw new IllegalArgumentException("关键词不存在");
        }
        String keyword = normalizeRequiredKeyword(blockedKeyword == null ? null : blockedKeyword.getKeyword());
        ensureKeywordUnique(keyword, id);
        int status = blockedKeyword != null && blockedKeyword.getStatus() != null && blockedKeyword.getStatus() == 0 ? 0 : 1;
        jdbcTemplate.update(
                "update forum_blocked_keyword set keyword = ?, status = ?, update_time = now() where id = ?",
                keyword,
                status,
                id
        );
        return getKeywordById(id);
    }

    public void deleteKeyword(Integer id) {
        ensureSchema();
        jdbcTemplate.update("delete from forum_blocked_keyword where id = ?", id);
    }

    // 管理端设置只有一条固定记录，id=1，避免后续出现多套配置导致审核规则不一致。
    public ForumModerationSettings getSettings() {
        ensureSchema();
        return loadSettings();
    }

    // 保存自动封禁策略；阈值必须大于 0，否则 service 直接返回业务错误。
    public ForumModerationSettings updateSettings(ForumModerationSettings settings) {
        ensureSchema();
        int autoBanEnabled = settings != null && settings.getAutoBanEnabled() != null && settings.getAutoBanEnabled() == 0 ? 0 : 1;
        int threshold = settings != null && settings.getViolationThreshold() != null ? settings.getViolationThreshold() : DEFAULT_THRESHOLD;
        if (threshold < 1) {
            throw new IllegalArgumentException("自动封禁阈值必须大于0");
        }
        jdbcTemplate.update(
                "update forum_moderation_setting set auto_ban_enabled = ?, violation_threshold = ?, update_time = now() where id = ?",
                autoBanEnabled,
                threshold,
                SETTINGS_ID
        );
        return loadSettings();
    }

    // 发帖和评论都会走这里：先找命中的启用关键词，再累计违规次数，必要时自动封禁。
    @Transactional
    public ForumModerationDecision moderateSubmission(Integer studentId, String scene, String... contents) {
        ensureSchema();
        if (studentId == null) {
            return new ForumModerationDecision(false, null, 0, 0, false, null);
        }

        Optional<ForumBlockedKeyword> matchedKeyword = findMatchedKeyword(contents);
        if (matchedKeyword.isEmpty()) {
            return new ForumModerationDecision(false, null, 0, 0, false, null);
        }

        String keyword = matchedKeyword.get().getKeyword();
        int violationCount = increaseViolationCount(studentId, keyword);
        ForumModerationSettings settings = loadSettings();
        int threshold = settings.getViolationThreshold() == null ? DEFAULT_THRESHOLD : settings.getViolationThreshold();
        boolean autoBanEnabled = settings.getAutoBanEnabled() == null || settings.getAutoBanEnabled() == 1;
        boolean autoBanned = autoBanEnabled && threshold > 0 && violationCount >= threshold;

        if (autoBanned) {
            autoBanStudent(studentId, keyword, violationCount);
        }

        return new ForumModerationDecision(
                true,
                keyword,
                violationCount,
                threshold,
                autoBanned,
                buildBlockedMessage()
        );
    }

    // 管理员手动解封后调用，清理自动拦截留下的违规计数和最近命中记录。
    public void resetViolationState(Integer userId) {
        ensureSchema();
        if (userId == null) {
            return;
        }
        ForumUserPermission permission = forumMapper.getPermissionByUserId(userId);
        if (permission == null) {
            return;
        }
        jdbcTemplate.update(
                "update forum_user_permission set violation_count = 0, auto_banned = 0, last_violation_keyword = null, last_violation_time = null, update_time = now() where user_id = ?",
                userId
        );
    }

    // 关键词匹配时忽略大小写，并兼容用户在内容中插入空格规避拦截的情况。
    private Optional<ForumBlockedKeyword> findMatchedKeyword(String... contents) {
        List<ForumBlockedKeyword> keywords = jdbcTemplate.query(
                "select id, keyword, status, create_time as createTime, update_time as updateTime " +
                        "from forum_blocked_keyword where status = 1 order by id asc",
                BeanPropertyRowMapper.newInstance(ForumBlockedKeyword.class)
        );

        for (ForumBlockedKeyword item : keywords) {
            String normalizedKeyword = normalizeComparableKeyword(item.getKeyword());
            if (normalizedKeyword == null) {
                continue;
            }
            for (String content : contents) {
                if (matches(content, normalizedKeyword)) {
                    return Optional.of(item);
                }
            }
        }
        return Optional.empty();
    }

    // 命中后立刻累计次数，给通知文案和自动封禁判断提供当前次数。
    private int increaseViolationCount(Integer studentId, String keyword) {
        ForumUserPermission permission = forumMapper.getPermissionByUserId(studentId);
        if (permission == null) {
            jdbcTemplate.update(
                    "insert into forum_user_permission(" +
                            "user_id, user_type, can_post, can_comment, ban_reason, ban_end_time, " +
                            "violation_count, auto_banned, last_violation_keyword, last_violation_time, create_time, update_time" +
                            ") values(?, 'student', 1, 1, null, null, 1, 0, ?, now(), now(), now())",
                    studentId,
                    keyword
            );
            return 1;
        }

        int nextCount = (permission.getViolationCount() == null ? 0 : permission.getViolationCount()) + 1;
        jdbcTemplate.update(
                "update forum_user_permission set violation_count = ?, last_violation_keyword = ?, last_violation_time = now(), update_time = now() where user_id = ?",
                nextCount,
                keyword,
                studentId
        );
        return nextCount;
    }

    // 达到阈值后禁止发帖和评论，并给学员发送封禁通知。
    private void autoBanStudent(Integer studentId, String keyword, int violationCount) {
        ForumUserPermission permission = forumMapper.getPermissionByUserId(studentId);
        String banReason = AUTO_BAN_REASON;
        if (permission == null) {
            jdbcTemplate.update(
                    "insert into forum_user_permission(" +
                            "user_id, user_type, can_post, can_comment, ban_reason, ban_end_time, " +
                            "violation_count, auto_banned, last_violation_keyword, last_violation_time, create_time, update_time" +
                            ") values(?, 'student', 0, 0, ?, null, ?, 1, ?, now(), now(), now())",
                    studentId,
                    banReason,
                    violationCount,
                    keyword
            );
        } else {
            jdbcTemplate.update(
                    "update forum_user_permission set can_post = 0, can_comment = 0, ban_reason = ?, ban_end_time = null, " +
                            "violation_count = ?, auto_banned = 1, last_violation_keyword = ?, last_violation_time = now(), update_time = now() where user_id = ?",
                    banReason,
                    violationCount,
                    keyword,
                    studentId
            );
        }

        ForumNotification notification = new ForumNotification();
        notification.setUserId(studentId);
        notification.setType("ban");
        notification.setPostId(0);
        notification.setFromUserId(0);
        notification.setFromUserName("系统通知");
        notification.setContentPreview(buildAutoBanNotificationMessage(violationCount));
        forumMapper.insertNotification(notification);
        pushForumNotification(studentId, notification);
    }

    private String buildBlockedMessage() {
        return BLOCKED_MESSAGE;
    }

    private String buildAutoBanNotificationMessage(int violationCount) {
        return "你已" + violationCount + "次违规发送违禁词，违反机构社区规定，现对你的账号进行封禁，解封时间：" + PERMANENT_BAN_TEXT;
    }

    private ForumModerationSettings loadSettings() {
        return jdbcTemplate.queryForObject(
                "select id, auto_ban_enabled as autoBanEnabled, violation_threshold as violationThreshold, " +
                        "create_time as createTime, update_time as updateTime " +
                        "from forum_moderation_setting where id = ?",
                BeanPropertyRowMapper.newInstance(ForumModerationSettings.class),
                SETTINGS_ID
        );
    }

    private ForumBlockedKeyword getKeywordById(Integer id) {
        List<ForumBlockedKeyword> list = jdbcTemplate.query(
                "select id, keyword, status, create_time as createTime, update_time as updateTime " +
                        "from forum_blocked_keyword where id = ?",
                BeanPropertyRowMapper.newInstance(ForumBlockedKeyword.class),
                id
        );
        return list.isEmpty() ? null : list.get(0);
    }

    private void ensureKeywordUnique(String keyword, Integer excludeId) {
        String sql = "select count(*) from forum_blocked_keyword where keyword = ?";
        List<Object> params = new ArrayList<>();
        params.add(keyword);
        if (excludeId != null) {
            sql += " and id <> ?";
            params.add(excludeId);
        }
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, params.toArray());
        if (count != null && count > 0) {
            throw new IllegalArgumentException("该关键词已存在");
        }
    }

    private boolean matches(String content, String normalizedKeyword) {
        if (content == null || content.isBlank()) {
            return false;
        }

        String normalizedContent = content.toLowerCase(Locale.ROOT);
        if (normalizedContent.contains(normalizedKeyword)) {
            return true;
        }

        String compactKeyword = normalizedKeyword.replaceAll("\\s+", "");
        if (compactKeyword.isEmpty()) {
            return false;
        }

        String compactContent = normalizedContent.replaceAll("\\s+", "");
        return compactContent.contains(compactKeyword);
    }

    private String normalizeRequiredKeyword(String keyword) {
        String normalizedKeyword = normalizeText(keyword);
        if (normalizedKeyword == null) {
            throw new IllegalArgumentException("关键词不能为空");
        }
        return normalizedKeyword;
    }

    private String normalizeComparableKeyword(String keyword) {
        String normalizedKeyword = normalizeText(keyword);
        return normalizedKeyword == null ? null : normalizedKeyword.toLowerCase(Locale.ROOT);
    }

    private String normalizeText(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    // 首次使用时自动补齐表和字段，避免老数据库升级后缺少 moderation 相关结构。
    private synchronized void ensureSchema() {
        if (schemaReady) {
            return;
        }

        jdbcTemplate.execute(
                "create table if not exists forum_blocked_keyword (" +
                        "id int primary key auto_increment," +
                        "keyword varchar(100) not null," +
                        "status tinyint not null default 1," +
                        "create_time datetime not null default current_timestamp," +
                        "update_time datetime not null default current_timestamp on update current_timestamp," +
                        "unique key uk_forum_blocked_keyword_keyword (keyword)" +
                        ") comment='forum blocked keywords'"
        );

        jdbcTemplate.execute(
                "create table if not exists forum_moderation_setting (" +
                        "id int primary key," +
                        "auto_ban_enabled tinyint not null default 1," +
                        "violation_threshold int not null default 3," +
                        "create_time datetime not null default current_timestamp," +
                        "update_time datetime not null default current_timestamp on update current_timestamp" +
                        ") comment='forum moderation settings'"
        );

        ensureColumn("forum_user_permission", "ban_reason",
                "alter table forum_user_permission add column ban_reason varchar(500) null comment '封号原因'");
        ensureColumn("forum_user_permission", "ban_end_time",
                "alter table forum_user_permission add column ban_end_time datetime null comment '封号结束时间'");
        ensureColumn("forum_user_permission", "violation_count",
                "alter table forum_user_permission add column violation_count int not null default 0 comment '累计违规次数'");
        ensureColumn("forum_user_permission", "auto_banned",
                "alter table forum_user_permission add column auto_banned tinyint not null default 0 comment '是否自动封禁'");
        ensureColumn("forum_user_permission", "last_violation_keyword",
                "alter table forum_user_permission add column last_violation_keyword varchar(100) null comment '最近命中违禁词'");
        ensureColumn("forum_user_permission", "last_violation_time",
                "alter table forum_user_permission add column last_violation_time datetime null comment '最近违规时间'");

        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from forum_moderation_setting where id = ?",
                Integer.class,
                SETTINGS_ID
        );
        if (count == null || count == 0) {
            jdbcTemplate.update(
                    "insert into forum_moderation_setting(id, auto_ban_enabled, violation_threshold, create_time, update_time) values(?, 1, ?, now(), now())",
                    SETTINGS_ID,
                    DEFAULT_THRESHOLD
            );
        }

        schemaReady = true;
    }

    private void ensureColumn(String tableName, String columnName, String alterSql) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.columns where table_schema = database() and table_name = ? and column_name = ?",
                Integer.class,
                tableName,
                columnName
        );
        if (count == null || count == 0) {
            jdbcTemplate.execute(alterSql);
        }
    }

    private void pushForumNotification(Integer userId, ForumNotification notification) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("type", notification.getType());
            data.put("postId", notification.getPostId());
            data.put("commentId", notification.getCommentId());
            data.put("fromUserId", notification.getFromUserId());
            data.put("fromUserName", notification.getFromUserName());
            data.put("contentPreview", notification.getContentPreview());
            data.put("unread", forumMapper.countUnreadNotifications(userId));
            leaveWebSocketHandler.notifyStudentForumEvent(userId, "forum_notification", data);
        } catch (Exception ignored) {
        }
    }
}
