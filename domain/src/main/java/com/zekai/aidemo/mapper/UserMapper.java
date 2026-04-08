package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
}
