package org.lj.tails.controller;

import org.lj.tails.mapper.ForumMapper;
import org.lj.tails.pojo.CommentListVO;
import org.lj.tails.pojo.ForumNotification;
import org.lj.tails.pojo.ForumPost;
import org.lj.tails.pojo.ForumStudentVO;
import org.lj.tails.pojo.ForumUserPermission;
import org.lj.tails.pojo.PermissionSetDTO;
import org.lj.tails.pojo.PostListVO;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.ForumContentModerationService;
import org.lj.tails.websocket.LeaveWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端论坛综合管理控制器，负责论坛统计、分类、帖子、评论和学员论坛权限等后台接口。
 */
@RestController
@RequestMapping("/admin/forum")
public class AdminForumController {

    @Autowired
    private ForumMapper forumMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LeaveWebSocketHandler leaveWebSocketHandler;

    @Autowired
    private ForumContentModerationService forumContentModerationService;

    @GetMapping("/stats")
    public Result getStats() {
        Long postCount = forumMapper.countPosts(null, null, null);
        Long activeUsers = forumMapper.countActiveUsers();
        Long bannedUsers = forumMapper.countBannedUsers();
        Long commentCount = forumMapper.countComments();

        Map<String, Object> stats = new HashMap<>();
        stats.put("postCount", postCount);
        stats.put("commentCount", commentCount);
        stats.put("todayPosts", 0);
        stats.put("activeUsers", activeUsers);
        stats.put("bannedUsers", bannedUsers);
        return Result.success(stats);
    }

    @GetMapping("/categories")
    public Result getCategories() {
        return Result.success(forumMapper.listCategories());
    }

    @GetMapping("/posts")
    public Result getPosts(@RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Integer categoryId,
                           @RequestParam(required = false) Integer status) {
        Integer start = (page - 1) * pageSize;
        List<PostListVO> list = forumMapper.listPostsForAdmin(start, pageSize, keyword, categoryId, status);
        Long total = forumMapper.countPosts(keyword, categoryId, status);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return Result.success(result);
    }

    @GetMapping("/posts/{id}")
    public Result getPostDetail(@PathVariable Integer id) {
        ForumPost post = forumMapper.getPostDetailById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", post.getId());
        result.put("title", post.getTitle());
        result.put("content", post.getContent());
        result.put("authorId", post.getStudentId());
        result.put("authorName", post.getStudentName());
        result.put("categoryId", post.getCategoryId());
        result.put("categoryName", post.getCategoryName());
        result.put("status", post.getStatus());
        result.put("isTop", post.getIsTop());
        result.put("isEssence", post.getIsEssence());
        result.put("viewCount", post.getViewCount());
        result.put("commentCount", post.getCommentCount());
        result.put("likeCount", post.getLikeCount());
        result.put("createTime", post.getCreateTime());
        return Result.success(result);
    }

    @PutMapping("/posts/{id}/status")
    public Result updatePostStatus(@PathVariable Integer id, @RequestBody Map<String, Integer> params) {
        ForumPost post = forumMapper.getPostById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        Integer isTop = params.getOrDefault("isTop", post.getIsTop());
        Integer isEssence = params.getOrDefault("isEssence", post.getIsEssence());
        Integer status = params.getOrDefault("status", post.getStatus());
        forumMapper.updatePostStatus(id, isTop, isEssence, status);
        return Result.success("更新成功");
    }

    @DeleteMapping("/posts/{id}")
    public Result deletePost(@PathVariable Integer id) {
        ForumPost post = forumMapper.getPostById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        forumMapper.deleteCommentsByPostIds(List.of(id));
        forumMapper.deletePostsByIds(List.of(id));
        return Result.success("删除成功");
    }

    @PostMapping("/posts/batch-delete")
    public Result batchDeletePosts(@RequestBody Map<String, List<Integer>> params) {
        List<Integer> ids = params.get("ids");
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的帖子");
        }

        forumMapper.deleteCommentsByPostIds(ids);
        forumMapper.deletePostsByIds(ids);
        return Result.success("批量删除成功");
    }

    @GetMapping("/comments")
    public Result getAllComments(@RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Integer postId) {
        Integer start = (page - 1) * pageSize;
        List<CommentListVO> list = forumMapper.listAllCommentsForAdmin(start, pageSize, keyword, postId);
        Long total = forumMapper.countComments();

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return Result.success(result);
    }

    @GetMapping("/comments/post/{postId}")
    public Result getComments(@PathVariable Integer postId) {
        return Result.success(forumMapper.listCommentsForAdmin(postId));
    }

    @DeleteMapping("/comments/{id}")
    public Result deleteComment(@PathVariable Integer id) {
        forumMapper.deleteComment(id);
        return Result.success("删除成功");
    }

    @GetMapping("/permission/{userId}")
    public Result getPermission(@PathVariable Integer userId) {
        ForumUserPermission permission = forumMapper.getPermissionByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        if (permission == null) {
            result.put("canPost", true);
            result.put("canComment", true);
        } else {
            result.put("canPost", permission.getCanPost() == null || permission.getCanPost() == 1);
            result.put("canComment", permission.getCanComment() == null || permission.getCanComment() == 1);
        }
        return Result.success(result);
    }

    @PostMapping("/permission")
    public Result setPermission(@RequestBody PermissionSetDTO dto) {
        if (dto.getUserId() == null) {
            return Result.error("用户ID不能为空");
        }

        ForumUserPermission existing = forumMapper.getPermissionByUserId(dto.getUserId());
        int canPost = Boolean.TRUE.equals(dto.getCanPost()) ? 1 : 0;
        int canComment = Boolean.TRUE.equals(dto.getCanComment()) ? 1 : 0;

        if (existing == null) {
            forumMapper.insertPermission(dto.getUserId(), "student", canPost, canComment, null, null);
        } else {
            forumMapper.updatePermission(dto.getUserId(), canPost, canComment, null, null);
        }
        return Result.success("权限设置成功");
    }

    @GetMapping("/students")
    public Result getStudents(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String status) {
        Integer start = (page - 1) * pageSize;
        List<ForumStudentVO> list = forumMapper.listStudentsWithPermission(start, pageSize, keyword, status);
        Long total = forumMapper.countStudents(keyword, status);

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return Result.success(result);
    }

    @GetMapping("/students/{studentId}/permission")
    public Result getStudentPermission(@PathVariable Integer studentId) {
        ensureForumPermissionColumns();
        ForumUserPermission permission = forumMapper.getPermissionByUserId(studentId);
        Map<String, Object> result = new HashMap<>();
        result.put("userId", studentId);
        if (permission == null) {
            result.put("isBanned", 0);
            result.put("canPost", 1);
            result.put("canComment", 1);
            result.put("canView", 1);
            result.put("banReason", "");
            result.put("banEndTime", null);
            result.put("violationCount", 0);
            result.put("autoBanned", 0);
            result.put("lastViolationKeyword", "");
            result.put("lastViolationTime", null);
        } else {
            boolean banned = isFullyBanned(permission);
            result.put("isBanned", banned ? 1 : 0);
            result.put("canPost", permission.getCanPost() == null ? 1 : permission.getCanPost());
            result.put("canComment", permission.getCanComment() == null ? 1 : permission.getCanComment());
            result.put("canView", 1);
            result.put("banReason", permission.getBanReason() == null ? "" : permission.getBanReason());
            result.put("banEndTime", permission.getBanEndTime());
            result.put("violationCount", permission.getViolationCount() == null ? 0 : permission.getViolationCount());
            result.put("autoBanned", permission.getAutoBanned() == null ? 0 : permission.getAutoBanned());
            result.put("lastViolationKeyword", permission.getLastViolationKeyword() == null ? "" : permission.getLastViolationKeyword());
            result.put("lastViolationTime", permission.getLastViolationTime());
        }
        return Result.success(result);
    }

    @PutMapping("/students/{id}/permission")
    public Result setStudentPermission(@PathVariable Integer id, @RequestBody Map<String, Object> params) {
        ensureForumPermissionColumns();
        Boolean isBanned = convertToBoolean(params.get("isBanned"));
        String banReason = normalizeText(params.get("banReason"));
        String banEndTime = normalizeText(params.get("banEndTime"));

        int canPostValue;
        int canCommentValue;
        if (Boolean.TRUE.equals(isBanned)) {
            canPostValue = 0;
            canCommentValue = 0;
        } else {
            canPostValue = convertToBoolean(params.get("canPost")) ? 1 : 0;
            canCommentValue = convertToBoolean(params.get("canComment")) ? 1 : 0;
            banReason = null;
            banEndTime = null;
        }

        ForumUserPermission existing = forumMapper.getPermissionByUserId(id);
        boolean wasFullyBanned = isFullyBanned(existing);
        if (existing == null) {
            forumMapper.insertPermission(id, "student", canPostValue, canCommentValue, banReason, banEndTime);
        } else {
            forumMapper.updatePermission(id, canPostValue, canCommentValue, banReason, banEndTime);
        }

        ForumUserPermission updated = forumMapper.getPermissionByUserId(id);
        boolean isFullyBannedNow = isFullyBanned(updated);
        if (!wasFullyBanned && isFullyBannedNow) {
            createSystemNotification(id, "ban", buildBanNotificationContent(updated), 0);
        }
        if (wasFullyBanned && !isFullyBannedNow) {
            forumContentModerationService.resetViolationState(id);
            createSystemNotification(id, "unban", "你的论坛账号已解封，现在可以恢复正常发帖和评论。", 0);
        }
        return Result.success("权限设置成功");
    }

    @PutMapping("/students/{id}/unban")
    public Result unbanStudent(@PathVariable Integer id) {
        ensureForumPermissionColumns();
        ForumUserPermission existing = forumMapper.getPermissionByUserId(id);
        if (existing == null) {
            forumMapper.insertPermission(id, "student", 1, 1, null, null);
        } else {
            forumMapper.updatePermission(id, 1, 1, null, null);
        }
        forumContentModerationService.resetViolationState(id);
        createSystemNotification(id, "unban", "你的论坛账号已解封，现在可以恢复正常发帖和评论。", 0);
        return Result.success("解封成功");
    }

    private Boolean convertToBoolean(Object obj) {
        if (obj == null) {
            return false;
        }
        if (obj instanceof Boolean) {
            return (Boolean) obj;
        }
        if (obj instanceof Integer) {
            return ((Integer) obj) == 1;
        }
        if (obj instanceof Number) {
            return ((Number) obj).intValue() == 1;
        }
        if (obj instanceof String) {
            return "true".equalsIgnoreCase((String) obj) || "1".equals(obj);
        }
        return false;
    }

    private boolean isFullyBanned(ForumUserPermission permission) {
        return permission != null
                && permission.getCanPost() != null && permission.getCanPost() == 0
                && permission.getCanComment() != null && permission.getCanComment() == 0;
    }

    private String normalizeText(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    private String buildBanNotificationContent(ForumUserPermission permission) {
        StringBuilder content = new StringBuilder("你的论坛账号已被封禁，暂时无法发帖和评论。");
        if (permission != null && permission.getBanReason() != null && !permission.getBanReason().trim().isEmpty()) {
            content.append(" 原因：").append(permission.getBanReason().trim()).append("。");
        }
        if (permission != null && permission.getBanEndTime() != null) {
            content.append(" 解封时间：").append(permission.getBanEndTime()).append("。");
        } else {
            content.append(" 当前为永久封禁。");
        }
        return content.toString();
    }

    private void ensureForumPermissionColumns() {
        if (!hasColumn("forum_user_permission", "ban_reason")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN ban_reason varchar(500) NULL COMMENT '封号原因'");
        }
        if (!hasColumn("forum_user_permission", "ban_end_time")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN ban_end_time datetime NULL COMMENT '封号结束时间'");
        }
        if (!hasColumn("forum_user_permission", "violation_count")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN violation_count int NOT NULL DEFAULT 0 COMMENT '违禁词累计次数'");
        }
        if (!hasColumn("forum_user_permission", "auto_banned")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN auto_banned tinyint NOT NULL DEFAULT 0 COMMENT '是否自动封禁'");
        }
        if (!hasColumn("forum_user_permission", "last_violation_keyword")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN last_violation_keyword varchar(100) NULL COMMENT '最近命中违禁词'");
        }
        if (!hasColumn("forum_user_permission", "last_violation_time")) {
            jdbcTemplate.execute("ALTER TABLE forum_user_permission ADD COLUMN last_violation_time datetime NULL COMMENT '最近违规时间'");
        }
    }

    private boolean hasColumn(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.columns where table_schema = database() and table_name = ? and column_name = ?",
                Integer.class,
                tableName,
                columnName
        );
        return count != null && count > 0;
    }

    private void createSystemNotification(Integer userId, String type, String contentPreview, Integer postId) {
        ForumNotification notification = new ForumNotification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setPostId(postId);
        notification.setFromUserId(0);
        notification.setFromUserName("系统通知");
        notification.setContentPreview(contentPreview);
        forumMapper.insertNotification(notification);
        pushForumNotification(userId, notification);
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
