package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortraitOverviewVO {
    private Long studentCount;
    private Long warningCount;
    private Long highRiskCount;
    private Double averageAttendanceRate;
    private Double averageRiskScore;
}
