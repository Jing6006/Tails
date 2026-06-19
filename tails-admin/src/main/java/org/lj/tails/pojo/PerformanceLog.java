package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
//绩效扣分
public class PerformanceLog {
    private Integer id;
    private Integer studentId;
    private String studentName;
    private Integer score; // 扣分分值
    private String reason; // 扣分原因
    private LocalDateTime createTime;
}