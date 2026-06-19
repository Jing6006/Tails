package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设置权限请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionSetDTO {
    private Integer userId;
    private Boolean canPost;
    private Boolean canComment;
}
