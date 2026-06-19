package org.lj.tails.service.Impl;

import org.lj.tails.mapper.NoticeMapper;
import org.lj.tails.pojo.Notice;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.service.NoticeService;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 公告
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    // Redis 缓存 key
    private static final String NOTICE_TOP5_KEY = "notice:top5";
    // 缓存过期时间：1天
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Autowired
    private NoticeMapper noticeMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void add(Notice notice) {
        notice.setCreateUserId(CurrentHolder.getCurrentId());
        notice.setCreateUserName(CurrentHolder.getCurrentName());
        noticeMapper.insert(notice);
        // 发布公告后，清除缓存，下次查询时重新加载
        redisUtil.deleteObject(NOTICE_TOP5_KEY);
    }

    @Override
    public List<Notice> getTop5() {
        // 1. 先从 Redis 查询
        try {
            List<Notice> notices = redisUtil.getCacheList(NOTICE_TOP5_KEY);
            if (notices != null && !notices.isEmpty()) {
                return notices;
            }
        } catch (Exception e) {
            // Redis 缓存读取失败（如序列化格式变更），清除旧缓存，直接走数据库
            redisUtil.deleteObject(NOTICE_TOP5_KEY);
        }
        // 2. Redis 无数据或读取失败，从 MySQL 查询
        List<Notice> notices = noticeMapper.selectTop5();
        if (notices != null && !notices.isEmpty()) {
            // 3. 重新缓存到 Redis
            try {
                redisUtil.setCacheList(NOTICE_TOP5_KEY, notices);
                redisUtil.expire(NOTICE_TOP5_KEY, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            } catch (Exception e) {
                // 缓存写入失败不影响主流程
            }
        }
        return notices;
    }

    @Override
    public PageResult<Notice> page(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Notice> rows = noticeMapper.selectPage(offset, pageSize);
        Long total = noticeMapper.count();
        return new PageResult<>(total, rows);
    }

    @Override
    public void delete(int id) {
        noticeMapper.deleteNotices(id);
        // 删除公告后，清除缓存
        redisUtil.deleteObject(NOTICE_TOP5_KEY);
    }
}