package org.lj.tails.service;

import org.lj.tails.pojo.Notice;
import org.lj.tails.pojo.PageResult;
import java.util.List;

/**
 * 公告实现类
 */
public interface NoticeService {
    void add(Notice notice);
    List<Notice> getTop5();
    PageResult<Notice> page(int page, int pageSize);

    void delete(int id);
}