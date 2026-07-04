package com.campus.market.controller;

import com.campus.market.model.LoginRequest;
import com.campus.market.model.LoginUser;
import com.campus.market.model.RespBean;
import com.campus.market.model.User;
import com.campus.market.security.JwtTokenUtil;
import com.campus.market.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
    }

    @PostMapping("/login")
    public RespBean<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        Map<String, Object> data = new HashMap<>();
        data.put("token", jwtTokenUtil.generateToken(loginUser.getUsername()));
        loginUser.getUser().setPassword(null);
        data.put("user", loginUser.getUser());
        return RespBean.ok("登录成功", data);
    }

    @PostMapping("/register")
    public RespBean<User> register(@RequestBody User user) {
        return RespBean.ok("注册成功", userService.register(user));
    }
}
