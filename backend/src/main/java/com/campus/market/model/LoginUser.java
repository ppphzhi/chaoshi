package com.campus.market.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class LoginUser implements UserDetails {
    private final User user;

    public LoginUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<String> authorities = new ArrayList<>();
        authorities.add(user.getRole());
        if ("ROLE_ADMIN".equals(user.getRole()) || "ROLE_SUPER_ADMIN".equals(user.getRole())) {
            authorities.addAll(Arrays.asList(
                    "ADMIN_STATS_VIEW",
                    "ADMIN_PRODUCT_MANAGE",
                    "ADMIN_USER_MANAGE",
                    "ADMIN_ORDER_MANAGE",
                    "ADMIN_REPORT_MANAGE",
                    "ADMIN_CATEGORY_MANAGE",
                    "ADMIN_CONTENT_MANAGE"
            ));
        }
        return authorities.stream().map(SimpleGrantedAuthority::new).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getEnabled());
    }
}
