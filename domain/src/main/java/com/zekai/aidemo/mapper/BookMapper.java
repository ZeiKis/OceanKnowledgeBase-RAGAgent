package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface BookMapper extends BaseMapper<Book> {
    
    @Update("UPDATE marine_book SET views = views + 1 WHERE id = #{id}")
    void incrementViews(Long id);
}