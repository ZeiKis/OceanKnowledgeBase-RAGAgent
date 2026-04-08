package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zekai.aidemo.entity.User;
import com.zekai.aidemo.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {
    
    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getUserId);
        
        return list(wrapper);
    }
    
    /**
     * 根据 ID 获取用户详情
     */
    public User getUserDetail(Long userId) {
        return getById(userId);
    }
    
    /**
     * 根据账号查询用户
     */
    public User getUserByAccount(String account) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount, account);
        
        return getOne(wrapper);
    }
    
    /**
     * 创建用户
     */
    @Transactional
    public User createUser(User user) {
        save(user);
        return user;
    }
    
    /**
     * 更新用户
     */
    @Transactional
    public User updateUser(Long userId, User user) {
        User existingUser = getById(userId);
        if (existingUser != null) {
            user.setUserId(userId);
            updateById(user);
            return user;
        }
        return null;
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public boolean deleteUser(Long userId) {
        return removeById(userId);
    }
}
