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
public class UserRole {
    private Integer id;  // 主键id
    private Integer userId;         // 用户id
    private Integer roleId;    // 角色id
    private Date createDate;   // 创建时间
}
