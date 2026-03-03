package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "user_device_group", keepGlobalPrefix = true)
public class UserDeviceGroup {
    private Integer id;  // 主键id
    private Integer userId;    // 用户id
    private Integer groupId;  // 分组id
}
