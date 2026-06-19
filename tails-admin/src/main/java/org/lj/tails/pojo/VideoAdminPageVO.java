package org.lj.tails.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VideoAdminPageVO {
    private Long id;
    private String videoTitle;
    private Long categoryId;
    private String categoryName;
    private String videoOssUrl;
    private String coverUrl;
    private Long videoDuration;
    private Long fileSize;
    private Long uploadUserId;
    private String uploadUserName;
    private LocalDateTime uploadTime;
    private Integer status;
    private Integer delFlag;
    private Long learnerCount;
    private Long startedCount;
    private Long completedCount;
    private BigDecimal avgProgressPercent;
    private LocalDateTime lastStudyAt;
}
