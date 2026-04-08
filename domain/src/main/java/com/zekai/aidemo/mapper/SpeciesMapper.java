package com.zekai.aidemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zekai.aidemo.entity.Species;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SpeciesMapper extends BaseMapper<Species> {
    
    @Select("SELECT s.*, c.name as category_name " +
            "FROM marine_species s " +
            "LEFT JOIN marine_category c ON s.category_id = c.id " +
            "WHERE s.status = 1 " +
            "ORDER BY s.id")
    List<Species> findAllWithCategory();
}