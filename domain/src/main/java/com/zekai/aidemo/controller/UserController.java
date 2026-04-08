package com.zekai.aidemo.controller;

import com.zekai.aidemo.entity.User;
import com.zekai.aidemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 获取所有用户
     */
    @GetMapping
    public Map<String, Object> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<User> users = userService.getAllUsers();
            result.put("code", 200);
            result.put("data", users);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据账号查询用户
     */
    @GetMapping("/account/{account}")
    public Map<String, Object> getUserByAccount(@PathVariable String account) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.getUserByAccount(account);
            if (user != null) {
                result.put("code", 200);
                result.put("data", user);
                result.put("message", "success");
            } else {
                result.put("code", 404);
                result.put("message", "用户不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{userId}")
    public Map<String, Object> getUserDetail(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userService.getUserDetail(userId);
            if (user != null) {
                result.put("code", 200);
                result.put("data", user);
                result.put("message", "success");
            } else {
                result.put("code", 404);
                result.put("message", "用户不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 创建用户
     */
    @PostMapping
    public Map<String, Object> createUser(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            User createdUser = userService.createUser(user);
            result.put("code", 200);
            result.put("data", createdUser);
            result.put("message", "创建成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{userId}")
    public Map<String, Object> updateUser(@PathVariable Long userId, @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            User updatedUser = userService.updateUser(userId, user);
            if (updatedUser != null) {
                result.put("code", 200);
                result.put("data", updatedUser);
                result.put("message", "更新成功");
            } else {
                result.put("code", 404);
                result.put("message", "用户不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    public Map<String, Object> deleteUser(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = userService.deleteUser(userId);
            if (success) {
                result.put("code", 200);
                result.put("message", "删除成功");
            } else {
                result.put("code", 404);
                result.put("message", "用户不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}
