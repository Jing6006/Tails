package org.lj.tails.pojo;

import lombok.Data;

@Data
public class VideoPageQuery {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Long categoryId;
}
