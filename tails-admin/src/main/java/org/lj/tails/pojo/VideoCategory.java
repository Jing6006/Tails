package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoCategory {
    private Long id;
    private String categoryName;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
