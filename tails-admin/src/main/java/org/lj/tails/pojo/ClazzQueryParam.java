package org.lj.tails.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClazzQueryParam {
    private String name;
    private LocalDateTime begin;
    private LocalDateTime end;
    private Integer page = 1;
    private Integer pageSize = 10;

    // 为XML映射添加get方法
    public LocalDateTime getBegin() {
        return begin;
    }

    public LocalDateTime getEnd() {
        return end;
    }
}