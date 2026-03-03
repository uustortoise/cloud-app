package com.hotel.common.utils;

import com.hotel.model.user.Permit;
import com.hotel.model.user.Role;
import com.hotel.model.user.User;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class PermitUtil {

    public static ArrayList<String> getPermit(User user) {
        ArrayList<String> permits = new ArrayList<>();
        List<Role> roles = user.getRoles();
        for (Role role : roles) {
            if (role != null && StringUtils.hasLength(role.getKeyword())) {
                permits.add("ROLE_" + role.getKeyword());
            }
        }
        // 权限
        List<Permit> permitsList = user.getPermits();
        for (Permit permit : permitsList) {
            if (permit != null && StringUtils.hasLength(permit.getKeyword())) {
                permits.add(permit.getKeyword());
            }
        }
        return permits;
    }

}
