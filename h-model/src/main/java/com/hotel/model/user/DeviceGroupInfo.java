package com.hotel.model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DeviceGroupInfo {
    private Integer id;
    private String name;         // 分组名称
    private String description;    // 描述
    private List<Device> devices;
}
