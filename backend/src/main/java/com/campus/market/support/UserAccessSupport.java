package com.campus.market.support;

import com.campus.market.exception.BusinessException;
import com.campus.market.model.User;

public final class UserAccessSupport {
    private UserAccessSupport() {
    }

    public static void requireVerified(User user, String message) {
        if (!isVerified(user)) {
            throw new BusinessException(message);
        }
    }

    public static boolean isVerified(User user) {
        return user != null && ("APPROVED".equals(user.getVerifyStatus()) || isPrivileged(user));
    }

    public static boolean isPrivileged(User user) {
        if (user == null) {
            return false;
        }
        return "ROLE_ADMIN".equals(user.getRole()) || "ROLE_SUPER_ADMIN".equals(user.getRole());
    }
}
