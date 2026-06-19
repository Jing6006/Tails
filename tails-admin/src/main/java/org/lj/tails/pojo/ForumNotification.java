package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumNotification {
    private Integer id;
    private Integer userId;
    private String type;
    private Integer postId;
    private Integer commentId;
    private Integer fromUserId;
    private String fromUserName;
    private String contentPreview;
    private Integer isRead;
    private LocalDateTime createTime;
    private String postTitle;
}
