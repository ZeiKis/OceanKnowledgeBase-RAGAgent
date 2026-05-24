package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zekai.aidemo.dto.AuthResponse;
import com.zekai.aidemo.dto.LoginRequest;
import com.zekai.aidemo.dto.RegisterRequest;
import com.zekai.aidemo.entity.User;
import com.zekai.aidemo.enums.UserRole;
import com.zekai.aidemo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 用户登录
     */
    public AuthResponse login(LoginRequest request) {
        // 根据账号查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount, request.getAccount());
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 生成简单的 token（实际项目中建议使用 JWT）
        String token = generateSimpleToken(user.getUserId());
        
        return AuthResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .account(user.getAccount())
                .role(user.getRole())
                .token(token)
                .message("登录成功")
                .build();
    }
    
    /**
     * 用户注册
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 检查账号是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount, request.getAccount());
        User existingUser = userMapper.selectOne(wrapper);
        
        if (existingUser != null) {
            throw new RuntimeException("账号已被注册");
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setAccount(request.getAccount());
        // 使用 BCrypt 加密密码
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER.getCode());

        userMapper.insert(user);
        
        // 生成 token
        String token = generateSimpleToken(user.getUserId());
        
        return AuthResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .account(user.getAccount())
                .role(user.getRole())
                .token(token)
                .message("注册成功")
                .build();
    }
    
    /**
     * 生成简单 Token（实际项目建议使用 JWT）
     */
    private String generateSimpleToken(Long userId) {
        // 这里使用简单的 base64 编码，实际项目应该使用 JWT
        return "token_" + userId + "_" + System.currentTimeMillis();
    }
}
