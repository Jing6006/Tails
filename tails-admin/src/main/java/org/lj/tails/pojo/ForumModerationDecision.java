package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumModerationDecision {
    private boolean blocked;
    private String keyword;
    private Integer violationCount;
    private Integer violationThreshold;
    private boolean autoBanned;
    private String message;
}
