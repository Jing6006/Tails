package org.lj.tails.controller;

import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.VideoInfoSaveRequest;
import org.lj.tails.pojo.VideoPageQuery;
import org.lj.tails.pojo.VideoUploadSignatureRequest;
import org.lj.tails.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端视频学习控制器，负责视频分类、上传签名、视频保存、分页查询和删除。
 */
@RestController
@RequestMapping({"/admin/video-station", "/study"})
public class VideoAdminController {
    @Autowired
    private VideoService videoService;

    @GetMapping("/categories")
    public Result listCategories() {
        return Result.success(videoService.listAllCategoriesForAdmin());
    }

    @PostMapping("/upload/signature")
    public Result getUploadSignature(@RequestBody VideoUploadSignatureRequest request) {
        return Result.success(videoService.getUploadSignature(request));
    }

    @PostMapping("/videos")
    public Result saveVideo(@RequestBody VideoInfoSaveRequest request) {
        videoService.saveVideoInfo(request);
        return Result.success();
    }

    @GetMapping("/videos")
    public Result pageVideos(VideoPageQuery query) {
        return Result.success(videoService.pageAdmin(query));
    }

    @GetMapping("/videos/{id}/progress")
    public Result pageVideoProgress(@PathVariable Long id, VideoPageQuery query) {
        return Result.success(videoService.pageAdminProgress(id, query));
    }

    @DeleteMapping("/videos/{id}")
    public Result deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return Result.success();
    }
}
