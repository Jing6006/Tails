package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface ForumMapper {

    // 分类查询
    @Select("select id, name from forum_category order by display_order asc")
    List<Map<String, Object>> listCategories();

    // 帖子列表（含分页和动态搜索）
    List<ForumPost> listPosts(@Param("start") Integer start,
                              @Param("pageSize") Integer pageSize,
                              @Param("categoryId") Integer categoryId,
                              @Param("keyword") String keyword,
                              @Param("studentId") Integer studentId);

    // 插入帖子
    @Insert("insert into forum_post(title, content, images, category_id, student_id, student_name, create_time, update_time) " +
            "values(#{title}, #{content}, #{images}, #{categoryId}, #{studentId}, #{studentName}, now(), now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertPost(ForumPost post);

    // 获取单条帖子
    @Select("select p.*, c.name as category_name from forum_post p " +
            "left join forum_category c on p.category_id = c.id where p.id = #{id}")
    ForumPost getPostById(Integer id);

    // 增加浏览量
    @Update("update forum_post set view_count = view_count + 1 where id = #{id}")
    void incrementViewCount(Integer id);

    // 评论列表
    @Select("select id, post_id as postId, parent_id as parentId, content, image, " +
            "student_id as studentId, student_name as studentName, " +
            "reply_to_user_id as replyToUserId, reply_to_user_name as replyToUserName, " +
            "status, create_time as createTime, update_time as updateTime " +
            "from forum_comment where post_id = #{postId} order by create_time asc")
    List<Map<String, Object>> listComments(Integer postId);

    @Select("select count(*) from forum_post where status = 1")
    Long countTotalPosts();

    @Select("select count(*) from forum_comment")
    Long countTotalComments();

    @Select("select count(*) from forum_category")
    Long countCategoryCount();

    @Select("select count(*) from forum_post where status = 1 and is_essence = 1")
    Long countFeaturedPostCount();

    @Select("select count(distinct student_id) from forum_post where status = 1")
    Long countActiveUsers();

    @Select("select count(*) from forum_post where student_id = #{studentId} and status = 1")
    Long countPostsByStudentId(@Param("studentId") Integer studentId);

    @Select("select count(*) from forum_comment where student_id = #{studentId}")
    Long countCommentsByStudentId(@Param("studentId") Integer studentId);

    @Select("select coalesce(sum(like_count), 0) from forum_post where student_id = #{studentId} and status = 1")
    Long countReceivedLikesByStudentId(@Param("studentId") Integer studentId);

    List<ForumPost> listPostsByStudentId(@Param("studentId") Integer studentId,
                                         @Param("start") Integer start,
                                         @Param("pageSize") Integer pageSize);

    List<Map<String, Object>> listCommentsByStudentId(@Param("studentId") Integer studentId,
                                                      @Param("start") Integer start,
                                                      @Param("pageSize") Integer pageSize);

    // 插入评论
    @Insert("insert into forum_comment(post_id, parent_id, content, image, student_id, student_name, " +
            "reply_to_user_id, reply_to_user_name, create_time) " +
            "values(#{postId}, #{parentId}, #{content}, #{image}, #{studentId}, #{studentName}, " +
            "#{replyToUserId}, #{replyToUserName}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertComment(Map<String, Object> comment);

    // 更新帖子评论数
    @Update("update forum_post set comment_count = comment_count + 1 where id = #{postId}")
    void updatePostCommentCount(Integer postId);

    @Update("update forum_post set comment_count = (select count(*) from forum_comment where post_id = #{postId}) where id = #{postId}")
    void refreshPostCommentCount(@Param("postId") Integer postId);

    // 点赞检查
    @Select("select count(*) from forum_like where student_id = #{studentId} and post_id = #{postId}")
    int checkLike(@Param("studentId") Integer studentId, @Param("postId") Integer postId);

    // 插入点赞
    @Insert("insert into forum_like(student_id, post_id, create_time) values(#{studentId}, #{postId}, now())")
    void insertLike(@Param("studentId") Integer studentId, @Param("postId") Integer postId);

    // 删除点赞
    @Delete("delete from forum_like where student_id = #{studentId} and post_id = #{postId}")
    void deleteLike(@Param("studentId") Integer studentId, @Param("postId") Integer postId);

    // 更新帖子点赞数
    @Update("update forum_post set like_count = like_count + #{offset} where id = #{postId}")
    void updatePostLikeCount(@Param("postId") Integer postId, @Param("offset") Integer offset);

    @Select("select student_id from forum_post where id = #{id} limit 1")
    Integer getPostOwnerId(@Param("id") Integer id);

    @Select("select student_id from forum_comment where id = #{id} limit 1")
    Integer getCommentOwnerId(@Param("id") Integer id);

    @Select("select post_id from forum_comment where id = #{id} limit 1")
    Integer getCommentPostId(@Param("id") Integer id);

    @Delete("delete from forum_comment where post_id = #{postId}")
    void deleteCommentsByPostId(@Param("postId") Integer postId);

    @Delete("delete from forum_like where post_id = #{postId}")
    void deleteLikesByPostId(@Param("postId") Integer postId);

    @Delete("delete from forum_post where id = #{id} and student_id = #{studentId}")
    int deletePostByStudent(@Param("id") Integer id, @Param("studentId") Integer studentId);

    @Delete("delete from forum_comment where id = #{id} and student_id = #{studentId}")
    int deleteCommentByStudent(@Param("id") Integer id, @Param("studentId") Integer studentId);

    // ==================== 管理端接口 ====================

    // 管理端帖子列表（分页，支持模糊查询）
    List<PostListVO> listPostsForAdmin(@Param("start") Integer start,
                                        @Param("pageSize") Integer pageSize,
                                        @Param("keyword") String keyword,
                                        @Param("categoryId") Integer categoryId,
                                        @Param("status") Integer status);

    // 统计帖子总数（支持条件查询）
    Long countPosts(@Param("keyword") String keyword,
                    @Param("categoryId") Integer categoryId,
                    @Param("status") Integer status);

    // 软删除帖子
    @Update("update forum_post set status = 0, update_time = now() where id = #{id}")
    void deletePost(Integer id);

    // 管理端评论列表（按帖子ID）
    List<CommentListVO> listCommentsForAdmin(@Param("postId") Integer postId);

    // 软删除评论（改为硬删除）
    @Delete("delete from forum_comment where id = #{id}")
    void deleteComment(Integer id);

    // ==================== 权限管理 ====================

    // 获取用户权限
    @Select("select * from forum_user_permission where user_id = #{userId}")
    ForumUserPermission getPermissionByUserId(Integer userId);

    @Insert("insert into forum_user_permission(user_id, user_type, can_post, can_comment, ban_reason, ban_end_time, create_time, update_time) " +
            "values(#{userId}, #{userType}, #{canPost}, #{canComment}, #{banReason}, #{banEndTime}, now(), now())")
    void insertPermission(@Param("userId") Integer userId,
                          @Param("userType") String userType,
                          @Param("canPost") Integer canPost,
                          @Param("canComment") Integer canComment,
                          @Param("banReason") String banReason,
                          @Param("banEndTime") String banEndTime);

    @Update("update forum_user_permission set can_post = #{canPost}, can_comment = #{canComment}, ban_reason = #{banReason}, ban_end_time = #{banEndTime}, update_time = now() where user_id = #{userId}")
    void updatePermission(@Param("userId") Integer userId,
                          @Param("canPost") Integer canPost,
                          @Param("canComment") Integer canComment,
                          @Param("banReason") String banReason,
                          @Param("banEndTime") String banEndTime);

    // ==================== 统计接口 ====================

    // 统计封禁账号数（被禁止发帖或评论的用户数）
    @Select("select count(*) from forum_user_permission where can_post = 0 or can_comment = 0")
    Long countBannedUsers();

    // 统计评论总数
    @Select("select count(*) from forum_comment")
    Long countComments();

    // 获取所有评论列表（分页，支持模糊查询）
    List<CommentListVO> listAllCommentsForAdmin(@Param("start") Integer start,
                                                  @Param("pageSize") Integer pageSize,
                                                  @Param("keyword") String keyword,
                                                  @Param("postId") Integer postId);

    // ==================== 帖子管理 ====================

    // 获取帖子详情（带分类名称）
    ForumPost getPostDetailById(@Param("id") Integer id);

    // 更新帖子状态（置顶/精华/显示隐藏）
    @Update("update forum_post set is_top = #{isTop}, is_essence = #{isEssence}, status = #{status}, update_time = now() where id = #{id}")
    void updatePostStatus(@Param("id") Integer id,
                          @Param("isTop") Integer isTop,
                          @Param("isEssence") Integer isEssence,
                          @Param("status") Integer status);

    // 批量删除帖子
    void deletePostsByIds(@Param("ids") List<Integer> ids);

    // 删除帖子的关联评论
    void deleteCommentsByPostIds(@Param("postIds") List<Integer> postIds);

    // ==================== 学生权限管理 ====================

    // 获取学生权限列表（分页）
    List<ForumStudentVO> listStudentsWithPermission(@Param("start") Integer start,
                                                          @Param("pageSize") Integer pageSize,
                                                          @Param("keyword") String keyword,
                                                          @Param("status") String status);

    // 统计学生总数
    Long countStudents(@Param("keyword") String keyword, @Param("status") String status);

    // ==================== 论坛通知 ====================

    @Select("select student_id from forum_comment where id = #{id} limit 1")
    Integer getCommentAuthorId(@Param("id") Integer id);

    @Insert("insert into forum_notification(user_id, type, post_id, comment_id, from_user_id, from_user_name, content_preview, is_read, create_time) " +
            "values(#{userId}, #{type}, #{postId}, #{commentId}, #{fromUserId}, #{fromUserName}, #{contentPreview}, 0, now())")
    void insertNotification(ForumNotification notification);

    @Select("select count(*) from forum_notification where user_id = #{userId} and is_read = 0")
    int countUnreadNotifications(@Param("userId") Integer userId);

    @Select("select n.id, n.user_id as userId, n.type, n.post_id as postId, n.comment_id as commentId, " +
            "n.from_user_id as fromUserId, n.from_user_name as fromUserName, n.content_preview as contentPreview, " +
            "n.is_read as isRead, n.create_time as createTime, p.title as postTitle " +
            "from forum_notification n left join forum_post p on n.post_id = p.id " +
            "where n.user_id = #{userId} order by n.is_read asc, n.create_time desc " +
            "limit #{start}, #{pageSize}")
    List<Map<String, Object>> listNotifications(@Param("userId") Integer userId,
                                                @Param("start") Integer start,
                                                @Param("pageSize") Integer pageSize);

    @Update("update forum_notification set is_read = 1 where id = #{id} and user_id = #{userId}")
    void markNotificationRead(@Param("id") Integer id, @Param("userId") Integer userId);

    @Update("update forum_notification set is_read = 1 where user_id = #{userId} and is_read = 0")
    void markAllNotificationsRead(@Param("userId") Integer userId);

    @Update("update forum_notification set is_read = 1 where user_id = #{userId} and post_id = #{postId} and is_read = 0")
    void markNotificationsReadByPost(@Param("userId") Integer userId, @Param("postId") Integer postId);

    @Delete("delete from forum_notification where post_id = #{postId}")
    void deleteNotificationsByPostId(@Param("postId") Integer postId);
}
