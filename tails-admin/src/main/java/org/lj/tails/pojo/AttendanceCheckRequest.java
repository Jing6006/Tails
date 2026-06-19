package org.lj.tails.pojo;

import lombok.Data;

@Data
public class AttendanceCheckRequest {
    private Integer studentId;
    private String studentName;
    private String type;
    private Double longitude;
    private Double latitude;
    private String coordinateType;
    private String address;
}
