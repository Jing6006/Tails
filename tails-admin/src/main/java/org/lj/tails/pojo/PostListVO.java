package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 管理端帖子列表VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostListVO {
    private Integer id;
    private String title;
    private String content;
    private Integer authorId;
    private String authorName;
    private String authorRole;
    private Integer status;
    private Integer categoryId;
    private String categoryName;
    private Integer isTop;
    private Integer isEssence;
    private Integer viewCount;
    private Integer commentCount;
    private Integer likeCount;
    private LocalDateTime createTime;
}
