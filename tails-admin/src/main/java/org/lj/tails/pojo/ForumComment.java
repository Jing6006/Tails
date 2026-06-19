package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumComment {
    private Integer id;
    private Integer postId;
    private Integer parentId;
    private String content;
    private String image;
    private Integer studentId;
    private String studentName;
    private Integer replyToUserId;
    private String replyToUserName;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
