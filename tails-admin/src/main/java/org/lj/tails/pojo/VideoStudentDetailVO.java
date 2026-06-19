package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoStudentDetailVO {
    private Long id;
    private String videoTitle;
    private Long categoryId;
    private String categoryName;
    private String videoOssUrl;
    private String coverUrl;
    private Long videoDuration;
    private Long fileSize;
    private Long uploadUserId;
    private LocalDateTime uploadTime;
    private Integer status;
    private Integer delFlag;
    private Long lastPositionSeconds;
    private Long maxPositionSeconds;
    private Integer progressPercent;
    private Boolean completed;
    private LocalDateTime lastStudyAt;
}
