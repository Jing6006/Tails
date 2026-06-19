package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VideoStudentListVO {
    private Long id;
    private String videoTitle;
    private Long categoryId;
    private String categoryName;
    private String coverUrl;
    private String videoOssUrl;
    private Long videoDuration;
    private LocalDateTime uploadTime;
    private Long lastPositionSeconds;
    private Long maxPositionSeconds;
    private Integer progressPercent;
    private Boolean completed;
    private LocalDateTime lastStudyAt;
}
