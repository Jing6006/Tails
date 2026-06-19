package org.lj.tails.pojo;

import lombok.Data;

@Data
public class PortraitQueryDTO {
    private Integer studentId;
    private String name;
    private Integer clazzId;
    private String month;
    private String riskLevel;
    private int page = 1;
    private int pageSize = 10;
}
