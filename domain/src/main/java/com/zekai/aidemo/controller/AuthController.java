package com.zekai.aidemo.controller;

import com.zekai.aidemo.dto.AuthResponse;
import com.zekai.aidemo.dto.LoginRequest;
import com.zekai.aidemo.dto.RegisterRequest;
import com.zekai.aidemo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody @Validated LoginRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            AuthResponse response = authService.login(request);
            result.put("code", 200);
            result.put("data", response);
            result.put("message", "登录成功");
        } catch (Exception e) {
            result.put("code", 401);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody @Validated RegisterRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            AuthResponse response = authService.register(request);
            result.put("code", 200);
            result.put("data", response);
            result.put("message", "注册成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
