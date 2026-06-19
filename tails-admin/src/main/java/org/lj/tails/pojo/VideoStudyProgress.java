package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoStudyProgress {
    private Long id;
    private Long videoId;
    private Long studentUserId;
    private Long lastPositionSeconds;
    private Long maxPositionSeconds;
    private Long durationSeconds;
    private Integer completed;
    private LocalDateTime completedAt;
    private LocalDateTime lastStudyAt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
