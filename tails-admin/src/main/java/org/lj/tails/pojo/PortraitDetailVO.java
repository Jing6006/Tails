package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortraitDetailVO {
    private Integer studentId;
    private String studentName;
    private Integer clazzId;
    private String clazzName;
    private String month;
    private Integer checkCount;
    private Integer absentCount;
    private Double attendanceRate;
    private Integer leaveCount;
    private Integer disciplineScore;
    private Double engagementScore;
    private Integer postCount;
    private Integer commentCount;
    private Integer likeCount;
    private Double riskScore;
    private String riskLevel;
    private String warningTags;
}
