package com.campus.market.controller;

import com.campus.market.model.RespBean;
import com.campus.market.model.User;
import com.campus.market.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController extends BaseController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public RespBean<User> me() {
        return RespBean.ok("查询成功", userService.profile(currentUser().getId()));
    }

    @PutMapping("/me")
    public RespBean<Void> updateProfile(@RequestBody User user) {
        user.setId(currentUser().getId());
        userService.updateProfile(user);
        return RespBean.ok("保存成功");
    }

    @PostMapping("/verify")
    public RespBean<Void> submitVerify(@RequestBody User user) {
        user.setId(currentUser().getId());
        userService.submitVerify(user);
        return RespBean.ok("实名信息已提交，等待管理员审核");
    }
}
