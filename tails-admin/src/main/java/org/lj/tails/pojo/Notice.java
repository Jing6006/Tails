package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 公共实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notice {
    private Integer id;
    private String title;
    private String content;
    private Integer createUserId;
    private String createUserName;
    private LocalDateTime createTime;
    private Integer status; // 0:草稿, 1:已发布
}