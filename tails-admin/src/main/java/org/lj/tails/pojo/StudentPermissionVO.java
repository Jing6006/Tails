package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 学生权限列表VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentPermissionVO {
    private Integer id;
    private String name;
    private String username;
    private Integer canPost;
    private Integer canComment;
    private String status;  // normal-正常, banned-已封禁
}
