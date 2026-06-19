package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumUserPermission {
    private Integer id;
    private Integer userId;
    private String userType;
    private Integer canPost;
    private Integer canComment;
    private String banReason;
    private LocalDateTime banEndTime;
    private Integer violationCount;
    private Integer autoBanned;
    private String lastViolationKeyword;
    private LocalDateTime lastViolationTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
