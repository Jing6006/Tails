package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumBlockedKeyword {
    private Integer id;
    private String keyword;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
