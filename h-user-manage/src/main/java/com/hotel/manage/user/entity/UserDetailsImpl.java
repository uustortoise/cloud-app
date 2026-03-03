package com.hotel.manage.user.entity;

import com.hotel.model.user.Permit;
import com.hotel.model.user.Role;
import com.hotel.model.user.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserDetailsImpl implements UserDetails {

    User user;

    // 获取角色权限
    @Override
    public Collection<? extends SimpleGrantedAuthority> getAuthorities() {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        List<Role> roles = user.getRoles();
        if (roles != null) {
            for (Role role : roles) {
                if (role != null && StringUtils.hasLength(role.getKeyword())) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getKeyword()));
                }
            }
        }
        List<Permit> permits = user.getPermits();
        if (permits != null) {
            for (Permit permit : permits) {
                if (permit != null && StringUtils.hasLength(permit.getKeyword())) {
                    authorities.add(new SimpleGrantedAuthority(permit.getKeyword()));
                }
            }
            return authorities;
        }
        return authorities;
    }

    public List<Role> getRoles() {
        return user.getRoles();
    }

    public List<Permit> getPermits() {
        return user.getPermits();
    }

    public String getUHID() {
        return user.getUHID();
    }

    public Integer getId() {
        return user.getId();
    }

    public String getNickName() {
        return user.getNickName();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // 获取用户名
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    // 账号是否过期
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // 帐户是否锁定
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    // 凭证是否过期
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // 是否启用用户
    @Override
    public boolean isEnabled() {
        return user.getState() != null && user.getState() == 1;
    }

}
