package com.hotel.model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RolePermit {
    private Integer id;  // 主键id
    private Integer roleId;    // 角色id
    private Integer permitId;         // 权限id
    private Date createDate;   // 创建时间

    private List<Integer> permitIds;         // 权限id 列表

}
