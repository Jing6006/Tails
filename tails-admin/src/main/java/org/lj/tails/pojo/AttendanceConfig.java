package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceConfig {
    private Integer id;
    private String workStartTime;
    private String workEndTime;
    private String signMode;
    private String locationName;
    private String locationAddress;
    private Double longitude;
    private Double latitude;
    private Integer allowedRadius;
    private String mapProvider;
}
