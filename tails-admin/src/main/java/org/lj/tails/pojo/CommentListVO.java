package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 管理端评论列表VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentListVO {
    private Integer id;
    private Integer postId;
    private String content;
    private Integer authorId;
    private String authorName;
    private String authorRole;
    private Integer status;
    private LocalDateTime createTime;
}