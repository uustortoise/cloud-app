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
public class UserInfo {
    private Integer id;  // 主键id
    private Integer userId;    // 用户id
    private Integer deviceType;    // 设备类型
    private String deviceToken;  // 设备编号
    private Date createDate;   // 创建时间
    private Date updateDate;   // 更新时间
}
