package org.lj.tails.controller;

import org.lj.tails.mapper.ForumMapper;
import org.lj.tails.mapper.StudentMapper;
import org.lj.tails.pojo.CreateCommentDTO;
import org.lj.tails.pojo.CreatePostDTO;
import org.lj.tails.pojo.ForumModerationDecision;
import org.lj.tails.pojo.ForumNotification;
import org.lj.tails.pojo.ForumPost;
import org.lj.tails.pojo.ForumUserPermission;
import org.lj.tails.pojo.PostPermissionVO;
import org.lj.tails.pojo.Result;
import org.lj.tails.pojo.Student;
import org.lj.tails.service.ForumContentModerationService;
import org.lj.tails.utils.CurrentHolder;
import org.lj.tails.websocket.LeaveWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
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
 * 学员端论坛控制器，负责小程序论坛分类、帖子、评论、点赞、个人内容和通知接口。
 */
@RestController
@RequestMapping("/mobile/forum")
public class ForumController {

    @Autowired
    private ForumMapper forumMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private LeaveWebSocketHandler leaveWebSocketHandler;

    @Autowired
    private ForumContentModerationService forumContentModerationService;

    private Result studentLoginRequired() {
        return Result.error("Student login required");
    }

    private Student resolveCurrentStudent() {
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId == null) {
            return null;
        }
        if (CurrentHolder.getCurrentRoleType() != null) {
            return null;
        }
        try {
            return studentMapper.getById(currentId);
        } catch (Exception ignored) {
            return null;
        }
    }

    private Integer resolveCurrentStudentId() {
        Student currentStudent = resolveCurrentStudent();
        return currentStudent == null ? null : currentStudent.getId();
    }

    private String resolveStudentName(Integer studentId, String studentName) {
        Student currentStudent = resolveCurrentStudent();
        if (currentStudent != null && currentStudent.getName() != null && !currentStudent.getName().trim().isEmpty()) {
            return currentStudent.getName();
        }
        if (studentName != null && !studentName.trim().isEmpty()) {
            return studentName;
        }
        if (studentId == null) {
            return "Student";
        }
        try {
            Student student = studentMapper.getById(studentId);
            if (student != null && student.getName() != null && !student.getName().trim().isEmpty()) {
                return student.getName();
            }
        } catch (Exception ignored) {
        }
        return "Student";
    }

    private Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (text.isEmpty()) {
                return null;
            }
            return Integer.parseInt(text);
        }
        return null;
    }

    @GetMapping("/categories")
    public Result getCategories() {
        return Result.success(forumMapper.listCategories());
    }

    @GetMapping("/stats")
    public Result getStats(@RequestParam(required = false) Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        Map<String, Object> result = new HashMap<>();
        result.put("totalPosts", forumMapper.countTotalPosts());
        result.put("totalComments", forumMapper.countTotalComments());
        result.put("categoryCount", forumMapper.countCategoryCount());
        result.put("featuredPostCount", forumMapper.countFeaturedPostCount());
        result.put("activeUsers", forumMapper.countActiveUsers());
        result.put("myPostCount", currentStudentId == null ? 0 : forumMapper.countPostsByStudentId(currentStudentId));
        result.put("myCommentCount", currentStudentId == null ? 0 : forumMapper.countCommentsByStudentId(currentStudentId));
        result.put("myReceivedLikeCount", currentStudentId == null ? 0 : forumMapper.countReceivedLikesByStudentId(currentStudentId));
        return Result.success(result);
    }

    @GetMapping("/posts")
    public Result getPosts(@RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           @RequestParam(required = false) Integer categoryId,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Integer studentId) {
        Integer start = (page - 1) * pageSize;
        List<ForumPost> list = forumMapper.listPosts(
                start,
                pageSize,
                categoryId,
                keyword,
                resolveCurrentStudentId()
        );
        return Result.success(list);
    }

    @GetMapping("/permission/{userId}")
    public Result checkPermission(@PathVariable Integer userId) {
        Integer currentStudentId = resolveCurrentStudentId();
        Integer targetUserId = currentStudentId != null ? currentStudentId : userId;
        ForumUserPermission permission = forumMapper.getPermissionByUserId(targetUserId);
        PostPermissionVO vo = new PostPermissionVO();
        vo.setUserId(targetUserId);

        if (permission == null) {
            vo.setCanPost(true);
            vo.setCanComment(true);
            vo.setIsBanned(0);
            vo.setBanReason("");
            vo.setBanEndTime(null);
        } else {
            boolean canPost = permission.getCanPost() == null || permission.getCanPost() == 1;
            boolean canComment = permission.getCanComment() == null || permission.getCanComment() == 1;
            vo.setCanPost(canPost);
            vo.setCanComment(canComment);
            vo.setIsBanned((!canPost && !canComment) ? 1 : 0);
            vo.setBanReason(permission.getBanReason() == null ? "" : permission.getBanReason());
            vo.setBanEndTime(permission.getBanEndTime() == null ? null : permission.getBanEndTime().toString());
        }

        return Result.success(vo);
    }

    @PostMapping("/posts")
    public Result createPost(@RequestBody CreatePostDTO dto) {
        Student currentStudent = resolveCurrentStudent();
        if (currentStudent == null) {
            return studentLoginRequired();
        }

        Integer studentId = currentStudent.getId();
        String studentName = resolveStudentName(studentId, dto == null ? null : dto.getStudentName());
        ForumUserPermission permission = forumMapper.getPermissionByUserId(studentId);
        if (permission != null && permission.getCanPost() == 0) {
            return Result.error("账号已被封禁，请联系管理员");
        }

        ForumModerationDecision moderationDecision = forumContentModerationService.moderateSubmission(
                studentId,
                "post content",
                dto == null ? null : dto.getTitle(),
                dto == null ? null : dto.getContent()
        );
        if (moderationDecision.isBlocked()) {
            return Result.error(moderationDecision.getMessage());
        }

        ForumPost post = new ForumPost();
        post.setTitle(dto == null ? null : dto.getTitle());
        post.setContent(dto == null ? null : dto.getContent());
        post.setCategoryId(dto == null ? null : dto.getCategoryId());
        post.setImages(dto == null ? null : dto.getImages());
        post.setStudentId(studentId);
        post.setStudentName(studentName);

        forumMapper.insertPost(post);

        Map<String, Object> result = new HashMap<>();
        result.put("id", post.getId());
        result.put("title", post.getTitle());
        result.put("content", post.getContent());
        result.put("studentId", post.getStudentId());
        result.put("studentName", post.getStudentName());
        result.put("categoryId", post.getCategoryId());
        result.put("images", post.getImages());
        result.put("createTime", post.getCreateTime());
        return Result.success(result);
    }

    @Transactional
    @DeleteMapping("/posts/{id}")
    public Result deletePost(@PathVariable Integer id, @RequestParam(required = false) Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Integer ownerId = forumMapper.getPostOwnerId(id);
        if (ownerId == null) {
            return Result.error("Post not found");
        }
        if (!ownerId.equals(currentStudentId)) {
            return Result.error("You can only delete your own posts");
        }

        int deleted = forumMapper.deletePostByStudent(id, currentStudentId);
        if (deleted <= 0) {
            return Result.error("Delete failed");
        }
        forumMapper.deleteCommentsByPostId(id);
        forumMapper.deleteLikesByPostId(id);
        return Result.success("Deleted");
    }

    @GetMapping("/posts/{id}")
    public Result getPostDetail(@PathVariable Integer id) {
        forumMapper.incrementViewCount(id);
        ForumPost post = forumMapper.getPostById(id);
        return Result.success(post);
    }

    @GetMapping("/comments/{postId}")
    public Result getComments(@PathVariable Integer postId) {
        return Result.success(forumMapper.listComments(postId));
    }

    @GetMapping("/mine/summary")
    public Result getMineSummary(@RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("postCount", forumMapper.countPostsByStudentId(currentStudentId));
        result.put("commentCount", forumMapper.countCommentsByStudentId(currentStudentId));
        return Result.success(result);
    }

    @GetMapping("/mine/posts")
    public Result getMinePosts(@RequestParam Integer studentId,
                               @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "20") Integer pageSize) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Integer start = (page - 1) * pageSize;
        return Result.success(forumMapper.listPostsByStudentId(currentStudentId, start, pageSize));
    }

    @GetMapping("/mine/comments")
    public Result getMineComments(@RequestParam Integer studentId,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "20") Integer pageSize) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Integer start = (page - 1) * pageSize;
        return Result.success(forumMapper.listCommentsByStudentId(currentStudentId, start, pageSize));
    }

    @GetMapping("/comments/my")
    public Result getMyComments(@RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }
        return Result.success(forumMapper.listCommentsByStudentId(currentStudentId, 0, 200));
    }

    @PostMapping("/comments")
    public Result addComment(@RequestBody CreateCommentDTO dto) {
        Student currentStudent = resolveCurrentStudent();
        if (currentStudent == null) {
            return studentLoginRequired();
        }

        Integer studentId = currentStudent.getId();
        String studentName = resolveStudentName(studentId, dto == null ? null : dto.getStudentName());
        ForumUserPermission permission = forumMapper.getPermissionByUserId(studentId);
        if (permission != null && permission.getCanComment() == 0) {
            return Result.error("账号已被封禁，请联系管理员");
        }

        ForumModerationDecision moderationDecision = forumContentModerationService.moderateSubmission(
                studentId,
                "comment content",
                dto == null ? null : dto.getContent()
        );
        if (moderationDecision.isBlocked()) {
            return Result.error(moderationDecision.getMessage());
        }

        Map<String, Object> comment = new HashMap<>();
        comment.put("postId", dto == null ? null : dto.getPostId());
        comment.put("parentId", dto == null ? null : dto.getParentId());
        comment.put("content", dto == null ? null : dto.getContent());
        comment.put("image", dto == null ? null : dto.getImage());
        comment.put("studentId", studentId);
        comment.put("studentName", studentName);
        comment.put("replyToUserId", dto == null ? null : dto.getReplyToUserId());
        comment.put("replyToUserName", dto == null ? null : dto.getReplyToUserName());

        forumMapper.insertComment(comment);
        forumMapper.updatePostCommentCount(dto == null ? null : dto.getPostId());

        Object newCommentIdObj = comment.get("id");
        Integer newCommentId = newCommentIdObj instanceof Number ? ((Number) newCommentIdObj).intValue() : null;
        Integer receiverId;
        String notifyType;
        if (dto != null && dto.getParentId() != null) {
            receiverId = forumMapper.getCommentAuthorId(dto.getParentId());
            if (receiverId == null) {
                receiverId = dto.getReplyToUserId();
            }
            notifyType = "reply";
        } else {
            receiverId = forumMapper.getPostOwnerId(dto == null ? null : dto.getPostId());
            notifyType = "comment";
        }

        if (receiverId != null && !receiverId.equals(studentId)) {
            ForumNotification notification = new ForumNotification();
            notification.setUserId(receiverId);
            notification.setType(notifyType);
            notification.setPostId(dto == null ? null : dto.getPostId());
            notification.setCommentId(newCommentId);
            notification.setFromUserId(studentId);
            notification.setFromUserName(studentName);
            notification.setContentPreview(buildContentPreview(dto == null ? null : dto.getContent()));
            forumMapper.insertNotification(notification);
            pushForumNotification(receiverId, notification);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", newCommentId);
        result.put("postId", dto == null ? null : dto.getPostId());
        result.put("parentId", dto == null ? null : dto.getParentId());
        result.put("content", dto == null ? null : dto.getContent());
        result.put("image", dto == null ? null : dto.getImage());
        result.put("studentId", studentId);
        result.put("studentName", studentName);
        result.put("replyToUserId", dto == null ? null : dto.getReplyToUserId());
        result.put("replyToUserName", dto == null ? null : dto.getReplyToUserName());
        result.put("createTime", comment.get("createTime"));
        return Result.success(result);
    }

    private String buildContentPreview(String content) {
        if (content == null) {
            return "";
        }
        String trimmed = content.replaceAll("\\s+", " ").trim();
        return trimmed.length() > 60 ? trimmed.substring(0, 60) + "..." : trimmed;
    }

    @Transactional
    @DeleteMapping("/comments/{id}")
    public Result deleteComment(@PathVariable Integer id, @RequestParam(required = false) Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Integer ownerId = forumMapper.getCommentOwnerId(id);
        if (ownerId == null) {
            return Result.error("Comment not found");
        }
        if (!ownerId.equals(currentStudentId)) {
            return Result.error("You can only delete your own comments");
        }

        Integer postId = forumMapper.getCommentPostId(id);
        int deleted = forumMapper.deleteCommentByStudent(id, currentStudentId);
        if (deleted <= 0) {
            return Result.error("Delete failed");
        }
        if (postId != null) {
            forumMapper.refreshPostCommentCount(postId);
        }
        return Result.success("Deleted");
    }

    @PostMapping({"/like", "/posts/like"})
    public Result toggleLike(@RequestBody Map<String, Object> body) {
        Integer studentId = resolveCurrentStudentId();
        if (studentId == null) {
            return studentLoginRequired();
        }

        Integer postId = parseInteger(body == null ? null : body.get("postId"));
        if (postId == null) {
            return Result.error("postId is required");
        }

        boolean isLiked = forumMapper.checkLike(studentId, postId) > 0;
        if (isLiked) {
            forumMapper.deleteLike(studentId, postId);
            forumMapper.updatePostLikeCount(postId, -1);
        } else {
            forumMapper.insertLike(studentId, postId);
            forumMapper.updatePostLikeCount(postId, 1);
        }
        return Result.success(!isLiked);
    }

    @GetMapping("/notifications/unread-count")
    public Result getUnreadNotificationCount(@RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("unread", forumMapper.countUnreadNotifications(currentStudentId));
        return Result.success(result);
    }

    @GetMapping("/notifications/list")
    public Result listNotifications(@RequestParam Integer studentId,
                                    @RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "20") Integer pageSize) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        Integer start = (page - 1) * pageSize;
        return Result.success(forumMapper.listNotifications(currentStudentId, start, pageSize));
    }

    @PutMapping("/notifications/{id}/read")
    public Result markNotificationRead(@PathVariable Integer id, @RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        forumMapper.markNotificationRead(id, currentStudentId);
        pushForumUnreadSync(currentStudentId);
        return Result.success("Marked as read");
    }

    @PutMapping("/notifications/read-all")
    public Result markAllNotificationsRead(@RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        forumMapper.markAllNotificationsRead(currentStudentId);
        pushForumUnreadSync(currentStudentId);
        return Result.success("Marked all as read");
    }

    @PutMapping("/notifications/read-by-post/{postId}")
    public Result markNotificationsReadByPost(@PathVariable Integer postId, @RequestParam Integer studentId) {
        Integer currentStudentId = resolveCurrentStudentId();
        if (currentStudentId == null) {
            return studentLoginRequired();
        }

        forumMapper.markNotificationsReadByPost(currentStudentId, postId);
        pushForumUnreadSync(currentStudentId);
        return Result.success("Marked as read");
    }

    private void pushForumNotification(Integer receiverId, ForumNotification notification) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", receiverId);
            data.put("type", notification.getType());
            data.put("postId", notification.getPostId());
            data.put("commentId", notification.getCommentId());
            data.put("fromUserId", notification.getFromUserId());
            data.put("fromUserName", notification.getFromUserName());
            data.put("contentPreview", notification.getContentPreview());
            data.put("unread", forumMapper.countUnreadNotifications(receiverId));
            leaveWebSocketHandler.notifyStudentForumEvent(receiverId, "forum_notification", data);
        } catch (Exception ignored) {
        }
    }

    private void pushForumUnreadSync(Integer studentId) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("unread", forumMapper.countUnreadNotifications(studentId));
            leaveWebSocketHandler.notifyStudentForumEvent(studentId, "forum_unread_sync", data);
        } catch (Exception ignored) {
        }
    }
}
