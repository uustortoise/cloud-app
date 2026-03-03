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
public class Permit {
    private Integer id;  // 主键id
    private Integer parentId;   // 父权限Id
    private String permitName;         // 权限名
    private String keyword;    // 权限关键字
    private String description;    // 描述
    private Date createDate;   // 创建时间

}
