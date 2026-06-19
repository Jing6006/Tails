package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortraitWarningVO {
    private Integer studentId;
    private String studentName;
    private Integer clazzId;
    private String clazzName;
    private String warningType;
    private String warningTitle;
    private String warningReason;
    private String metricSnapshot;
    private String riskLevel;
    private Double riskScore;
    private String warningMonth;
    private String status;
    private String handlerName;
    private String handledTime;
}
