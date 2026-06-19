package org.lj.tails.controller;

import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.VideoPageQuery;
import org.lj.tails.pojo.VideoProgressReportRequest;
import org.lj.tails.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学员端视频学习控制器，负责学员查看分类、分页浏览视频、查看详情和上报学习进度。
 */
@RestController
@RequestMapping("/student/video-station")
public class VideoStudentController {
    @Autowired
    private VideoService videoService;

    @GetMapping("/categories")
    public Result listCategories() {
        return Result.success(videoService.listEnabledCategoriesForStudent());
    }

    @GetMapping("/videos")
    public Result pageVideos(VideoPageQuery query) {
        return Result.success(videoService.pageStudent(query));
    }

    @GetMapping("/videos/{id}")
    public Result getVideoDetail(@PathVariable Long id) {
        return Result.success(videoService.getStudentDetail(id));
    }

    @PostMapping("/videos/{id}/progress")
    public Result reportProgress(@PathVariable Long id, @RequestBody VideoProgressReportRequest request) {
        videoService.reportStudyProgress(id, request);
        return Result.success();
    }
}
