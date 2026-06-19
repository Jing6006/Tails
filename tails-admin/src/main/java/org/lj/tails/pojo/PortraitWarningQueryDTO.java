package org.lj.tails.pojo;

import lombok.Data;

@Data
public class PortraitWarningQueryDTO {
    private Integer studentId;
    private String name;
    private Integer clazzId;
    private String month;
    private String riskLevel;
    private String warningType;
    private String status;
    private int page = 1;
    private int pageSize = 10;
}
