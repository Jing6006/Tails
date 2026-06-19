package org.lj.tails.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuperAdmin {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String phone;
    private String image;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
