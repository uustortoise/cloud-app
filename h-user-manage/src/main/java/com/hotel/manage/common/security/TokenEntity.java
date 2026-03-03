package com.hotel.manage.common.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TokenEntity {
    private Integer userId;
    private Integer deviceGroupId;
    private String username;
    private long createDate;
    private String passwordModifyTarget;
}
