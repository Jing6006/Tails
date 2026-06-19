package org.lj.tails.pojo;

import lombok.Data;

@Data
public class VideoUploadSignatureRequest {
    private String fileName;
    private Long fileSize;
}
