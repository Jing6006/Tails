package org.lj.tails.pojo;

import lombok.Data;

@Data
public class VideoInfoSaveRequest {
    private String videoTitle;
    private Long categoryId;
    private String videoOssUrl;
    private String coverUrl;
    private Long videoDuration;
    private Long fileSize;
    private Integer status;
}
