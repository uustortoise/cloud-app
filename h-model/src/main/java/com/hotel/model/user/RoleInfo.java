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
public class RoleInfo {
    private Integer id;
    private String roleName;
    private String keyword;
    private String description;
    private List<Integer> permitIds;
}
