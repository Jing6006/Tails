package org.lj.tails.controller;

import org.lj.tails.mapper.ForumMapper;
import org.lj.tails.pojo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端旧版帖子管理控制器，负责后台帖子列表、详情、删除和论坛权限设置接口。
 */
@RestController
@RequestMapping("/api/post")
public class PostAdminController {

    @Autowired
    private ForumMapper forumMapper;

    /**
     * 获取帖子列表（分页）
     */
    @GetMapping("/list")
    public Result getPostList(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size) {
        Integer start = (page - 1) * size;
        List<PostListVO> list = forumMapper.listPostsForAdmin(start, size, null, null, null);
        Long total = forumMapper.countPosts(null, null, null);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return Result.success(result);
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/{id}")
    public Result getPostDetail(@PathVariable Integer id) {
        ForumPost post = forumMapper.getPostById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        
        PostListVO vo = new PostListVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setAuthorId(post.getStudentId());
        vo.setAuthorName(post.getStudentName());
        vo.setAuthorRole("学员");
        vo.setStatus(post.getStatus());
        vo.setCreateTime(post.getCreateTime());
        
        return Result.success(vo);
    }

    /**
     * 删除帖子（软删除）
     */
    @PostMapping("/delete/{id}")
    public Result deletePost(@PathVariable Integer id) {
        ForumPost post = forumMapper.getPostById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        forumMapper.deletePost(id);
        return Result.success("删除成功");
    }

    /**
     * 获取用户权限状态
     */
    @GetMapping("/permission/{userId}")
    public Result getUserPermission(@PathVariable Integer userId) {
        ForumUserPermission permission = forumMapper.getPermissionByUserId(userId);
        PostPermissionVO vo = new PostPermissionVO();
        vo.setUserId(userId);
        
        if (permission == null) {
            vo.setCanPost(true);
            vo.setCanComment(true);
        } else {
            vo.setCanPost(permission.getCanPost() == 1);
            vo.setCanComment(permission.getCanComment() == 1);
        }
        
        return Result.success(vo);
    }

    /**
     * 设置用户权限
     */
    @PostMapping("/permission/set")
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
}
