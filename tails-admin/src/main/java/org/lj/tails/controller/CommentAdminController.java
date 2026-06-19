package org.lj.tails.controller;

import org.lj.tails.mapper.ForumMapper;
import org.lj.tails.pojo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 管理端旧版评论管理控制器，负责按帖子查询评论和软删除评论。
 */
@RestController
@RequestMapping("/api/comment")
public class CommentAdminController {

    @Autowired
    private ForumMapper forumMapper;

    /**
     * 获取评论列表（按帖子ID）
     */
    @GetMapping("/list/{postId}")
    public Result getCommentList(@PathVariable Integer postId) {
        List<CommentListVO> list = forumMapper.listCommentsForAdmin(postId);
        return Result.success(list);
    }

    /**
     * 删除评论（软删除）
     */
    @PostMapping("/delete/{id}")
    public Result deleteComment(@PathVariable Integer id) {
        forumMapper.deleteComment(id);
        return Result.success("删除成功");
    }
}
