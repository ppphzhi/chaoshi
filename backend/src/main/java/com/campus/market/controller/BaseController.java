package com.campus.market.controller;

import com.campus.market.model.LoginUser;
import com.campus.market.model.RespBean;
import com.campus.market.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {
    protected User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return ((LoginUser) authentication.getPrincipal()).getUser();
    }

    protected <T> RespBean<T> queryOk(T data) {
        return RespBean.ok("查询成功", data);
    }

    protected RespBean<Void> actionOk(String message) {
        return RespBean.ok(message);
    }
}
