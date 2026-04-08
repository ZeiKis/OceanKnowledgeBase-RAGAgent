package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.zekai.aidemo.dto.SpeciesDTO;
import com.zekai.aidemo.entity.Category;
import com.zekai.aidemo.entity.Species;
import com.zekai.aidemo.mapper.CategoryMapper;
import com.zekai.aidemo.mapper.SpeciesMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SpeciesService extends ServiceImpl<SpeciesMapper, Species> {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    /**
     * 获取分类下的所有物种
     */
    public List<SpeciesDTO> getSpeciesByCategory(Long categoryId) {
        List<Species> species = lambdaQuery()
                .eq(Species::getCategoryId, categoryId)
                .eq(Species::getStatus, 1)
                .list();
        
        return species.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有物种
     */
    public List<SpeciesDTO> getAllSpecies() {
        List<Species> species = lambdaQuery()
                .eq(Species::getStatus, 1)
                .list();
        
        return species.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 搜索物种
     */
    public List<SpeciesDTO> searchSpecies(String keyword) {
        List<Species> species = lambdaQuery()
                .eq(Species::getStatus, 1)
                .and(w -> w.like(Species::getName, keyword)
                         .or()
                         .like(Species::getScientificName, keyword)
                         .or()
                         .like(Species::getFeatures, keyword))
                .list();
        
        return species.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 创建物种
     */
    @Transactional
    public SpeciesDTO createSpecies(SpeciesDTO speciesDTO) {
        Species species = new Species();
        BeanUtils.copyProperties(speciesDTO, species);
        species.setStatus(1);
        save(species);
        speciesDTO.setId(species.getId());
        return speciesDTO;
    }
    
    /**
     * 更新物种
     */
    @Transactional
    public SpeciesDTO updateSpecies(Long id, SpeciesDTO speciesDTO) {
        Species species = getById(id);
        if (species != null) {
            BeanUtils.copyProperties(speciesDTO, species, "id", "status");
            updateById(species);
            speciesDTO.setId(id);
            return speciesDTO;
        }
        return null;
    }
    
    /**
     * 删除物种
     */
    @Transactional
    public boolean deleteSpecies(Long id) {
        return removeById(id);
    }
    
    /**
     * 转换实体到DTO
     */
    private SpeciesDTO convertToDTO(Species species) {
        SpeciesDTO dto = new SpeciesDTO();
        BeanUtils.copyProperties(species, dto);
        
        // 获取分类名称
        Category category = categoryMapper.selectById(species.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getName());
        }
        
        return dto;
    }
}