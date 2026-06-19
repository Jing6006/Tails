package org.lj.tails.pojo;

import lombok.Data;

@Data
public class OssVideoUploadSignature {
    private String accessKeyId;
    private String policy;
    private String signature;
    private String dir;
    private String host;
    private String expire;
    private String callback;
    private String key;
    private Long maxSize;
    private String contentType;
}
