package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.UserMapper;
import com.campus.market.model.LoginUser;
import com.campus.market.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService implements UserDetailsService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        return new LoginUser(user);
    }

    public User register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    public User profile(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public void updateProfile(User user) {
        userMapper.updateProfile(user);
    }

    public void submitVerify(User user) {
        if (user.getRealName() == null || user.getRealName().trim().isEmpty() || user.getCampusNo() == null || user.getCampusNo().trim().isEmpty()) {
            throw new BusinessException("请填写真实姓名和学号/工号");
        }
        userMapper.submitVerify(user);
    }

    public List<User> list(String keyword, String verifyStatus) {
        List<User> users = userMapper.list(keyword, verifyStatus);
        users.forEach(user -> user.setPassword(null));
        return users;
    }

    public void updateVerify(Long id, String verifyStatus) {
        userMapper.updateVerify(id, verifyStatus);
    }

    public void updateEnabled(Long id, Boolean enabled) {
        userMapper.updateEnabled(id, enabled);
    }

    public void updateRole(Long id, String role) {
        userMapper.updateRole(id, role);
    }
}
