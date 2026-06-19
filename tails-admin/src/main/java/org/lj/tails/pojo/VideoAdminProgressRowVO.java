package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoAdminProgressRowVO {
    private Long studentId;
    private String studentName;
    private Long lastPositionSeconds;
    private Long maxPositionSeconds;
    private Long durationSeconds;
    private Integer progressPercent;
    private Boolean completed;
    private LocalDateTime lastStudyAt;
}
