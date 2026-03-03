package com.hotel.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class User {
    private Integer id;  // 主键id
    protected String username;         // 用户名
    private String password;    // 密码
    private String nickName;    // 昵称
    private String gender;      // 性别
    protected Integer state;      // 用户状态
    private Date createDate;   // 创建时间
    private Date updateDate;   // 修改时间
    @JsonProperty(value = "UHID")
    private String UHID;       //UHID
    private Integer groupId;       //设备分组ID
    protected List<Role> roles;   // 角色列表
    protected List<Permit> permits;   // 权限
    private Boolean hasAdmin;   // 拥有管理员角色
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String sortKey;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<Integer> roleIds;
}
