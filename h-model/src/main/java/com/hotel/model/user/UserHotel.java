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
public class UserHotel {
    private Integer id;  // 主键id
    private Integer userId;    // 用户id
    private String hotelId;    // 酒店id
    private String hotelName;  // 酒店名称
    private String hotelInfo;  // 酒店数据
    private Date createDate;   // 创建时间
    private Date updateDate;   // 更新时间
}
