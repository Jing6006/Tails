package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortraitStudentVO {
    private Integer studentId;
    private String studentName;
    private Integer clazzId;
    private String clazzName;
    private Double attendanceRate;
    private Integer leaveCount;
    private Integer disciplineScore;
    private Double engagementScore;
    private Double riskScore;
    private String riskLevel;
    private String warningTags;
}
