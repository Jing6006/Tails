package org.lj.tails.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {
    private Integer id;
    private Integer studentId;
    private String studentName;
    private String clazzName;
    private LocalDate attendanceDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime checkInTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime checkOutTime;
    private Double checkInLongitude;
    private Double checkInLatitude;
    private String checkInAddress;
    private Integer checkInDistance;
    private String checkInResult;
    private Double checkOutLongitude;
    private Double checkOutLatitude;
    private String checkOutAddress;
    private Integer checkOutDistance;
    private String checkOutResult;
}
