package org.lj.tails.pojo;

import java.time.LocalDateTime;

@SuppressWarnings({"all"})
/**
 @李璟
 **/
public class Dept {
    private Integer id;
    private String name;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Dept() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Dept(LocalDateTime updateTime, Integer id, String name, LocalDateTime createTime) {
        this.updateTime = updateTime;
        this.id = id;
        this.name = name;
        this.createTime = createTime;
    }
}