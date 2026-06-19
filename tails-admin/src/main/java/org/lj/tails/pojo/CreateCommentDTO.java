package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发表评论请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCommentDTO {
    private Integer postId;
    private String content;
    private String image;
    private Integer studentId;
    private String studentName;
    private Integer parentId;
    private Integer replyToUserId;
    private String replyToUserName;
}