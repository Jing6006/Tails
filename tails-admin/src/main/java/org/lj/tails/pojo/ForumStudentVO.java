package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumStudentVO {
    private Integer id;
    private String name;
    private String username;
    private String className;
    private Long postCount;
    private Long commentCount;
    private LocalDateTime lastPostTime;
    private Integer isBanned;
    private Integer canPost;
    private Integer canComment;
    private Integer canView;
    private String banReason;
    private LocalDateTime banEndTime;
    private Integer violationCount;
    private Integer autoBanned;
    private String lastViolationKeyword;
    private LocalDateTime lastViolationTime;
    private String status;
}
