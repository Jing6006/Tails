package org.lj.tails.controller;

import org.lj.tails.anno.OperateLog;
import org.lj.tails.pojo.Notice;
import org.lj.tails.pojo.PageResult;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 公告通知控制器，负责发布公告、查询最新公告和分页查询公告列表。
 */

@RestController
@RequestMapping("/notices")
public class NoticeController {
    @Autowired
    private NoticeService noticeService;

    @OperateLog
    @PostMapping
    public Result add(@RequestBody Notice notice) {
        noticeService.add(notice);
        return Result.success();
    }

    @GetMapping("/latest")
    public Result getLatest() {
        List<Notice> notices = noticeService.getTop5();
        return Result.success(notices);
    }

    @GetMapping
    public Result page(@RequestParam(defaultValue = "1") int page, 
                      @RequestParam(defaultValue = "20") int pageSize) {
        PageResult<Notice> result = noticeService.page(page, pageSize);
        return Result.success(result);
    }


    @DeleteMapping
    public Result deleteNotices(@RequestParam("ids") int id){
        noticeService.delete(id);
        return Result.success();
    }


}
