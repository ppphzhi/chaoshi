package com.campus.market.model;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LoginUserTest {
    @Test
    void adminRoleExposesFineGrainedAdminAuthorities() {
        LoginUser loginUser = new LoginUser(user("ROLE_ADMIN"));

        Set<String> authorities = loginUser.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("ROLE_ADMIN"));
        assertTrue(authorities.contains("ADMIN_STATS_VIEW"));
        assertTrue(authorities.contains("ADMIN_PRODUCT_MANAGE"));
        assertTrue(authorities.contains("ADMIN_USER_MANAGE"));
        assertTrue(authorities.contains("ADMIN_ORDER_MANAGE"));
        assertTrue(authorities.contains("ADMIN_REPORT_MANAGE"));
        assertTrue(authorities.contains("ADMIN_CATEGORY_MANAGE"));
        assertTrue(authorities.contains("ADMIN_CONTENT_MANAGE"));
    }

    @Test
    void regularUserDoesNotExposeAdminAuthorities() {
        LoginUser loginUser = new LoginUser(user("ROLE_USER"));

        Set<String> authorities = loginUser.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("ROLE_USER"));
        assertFalse(authorities.contains("ADMIN_PRODUCT_MANAGE"));
    }

    private static User user(String role) {
        User user = new User();
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }
}
