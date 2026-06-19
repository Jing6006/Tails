package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumModerationSettings {
    private Integer id;
    private Integer autoBanEnabled;
    private Integer violationThreshold;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
