package org.lj.tails.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VideoAdminProgressSummaryVO {
    private Long videoId;
    private Long learnerCount;
    private Long startedCount;
    private Long completedCount;
    private BigDecimal avgProgressPercent;
    private LocalDateTime lastStudyAt;
}
