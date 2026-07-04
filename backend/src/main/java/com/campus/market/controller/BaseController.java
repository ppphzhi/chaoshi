package com.campus.market.controller;

import com.campus.market.model.LoginUser;
import com.campus.market.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {
    protected User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return ((LoginUser) authentication.getPrincipal()).getUser();
    }
}
