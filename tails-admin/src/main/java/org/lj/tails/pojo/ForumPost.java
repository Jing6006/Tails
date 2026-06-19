package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForumPost {
    private Integer id;
    private String title;
    private String content;
    private String images;
    private Integer categoryId;
    private String categoryName;
    private Integer studentId;
    private String studentName;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isTop;
    private Integer isEssence;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}