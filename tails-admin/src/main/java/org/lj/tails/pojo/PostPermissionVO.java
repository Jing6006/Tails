package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户权限返回VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostPermissionVO {
    private Integer userId;
    private Boolean canPost;
    private Boolean canComment;
    private Integer isBanned;
    private String banReason;
    private String banEndTime;
}
