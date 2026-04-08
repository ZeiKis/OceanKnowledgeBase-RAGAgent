package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    @Select("SELECT c.*, COUNT(s.id) as species_count " +
            "FROM marine_category c " +
            "LEFT JOIN marine_species s ON c.id = s.category_id " +
            "WHERE c.status = 1 " +
            "GROUP BY c.id " +
            "ORDER BY c.sort_order, c.id")
    List<Category> findAllWithSpeciesCount();
}