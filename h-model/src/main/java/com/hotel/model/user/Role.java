package com.hotel.model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Role {
    private Integer id;  // 主键id
    private String roleName;         // 角色名
    private String keyword;    // 角色关键字
    private String description;    // 描述
    private Date createDate;   // 创建时间
}
