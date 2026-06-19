package org.lj.tails.pojo;

import lombok.Data;

@Data
public class VideoProgressReportRequest {
    private Long lastPositionSeconds;
    private Long maxPositionSeconds;
    private Long durationSeconds;
    private Boolean completed;
    private Boolean resetProgress;
}
