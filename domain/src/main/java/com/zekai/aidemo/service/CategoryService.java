package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.zekai.aidemo.dto.CategoryDTO;
import com.zekai.aidemo.entity.Category;
import com.zekai.aidemo.entity.Species;
import com.zekai.aidemo.mapper.CategoryMapper;
import com.zekai.aidemo.mapper.SpeciesMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {
    
    @Autowired
    private SpeciesMapper speciesMapper;
    
    /**
     * 获取所有分类（树形结构）
     */
    public List<CategoryDTO> getCategoryTree() {
        List<Category> allCategories = lambdaQuery()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder)
                .list();
        
        // 获取每个分类的物种数量
        Map<Long, Integer> speciesCountMap = getSpeciesCountMap();
        
        // 构建树形结构
        List<CategoryDTO> tree = buildTree(allCategories, null, speciesCountMap);
        return tree;
    }
    
    /**
     * 获取所有分类（扁平列表）
     */
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = lambdaQuery()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder)
                .list();
        
        Map<Long, Integer> speciesCountMap = getSpeciesCountMap();
        
        return categories.stream()
                .map(cat -> convertToDTO(cat, speciesCountMap.getOrDefault(cat.getId(), 0)))
                .collect(Collectors.toList());
    }
    
    /**
     * 创建分类
     */
    @Transactional
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setStatus(1);
        save(category);
        categoryDTO.setId(category.getId());
        return categoryDTO;
    }
    
    /**
     * 更新分类
     */
    @Transactional
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = getById(id);
        if (category != null) {
            BeanUtils.copyProperties(categoryDTO, category, "id", "status");
            updateById(category);
            categoryDTO.setId(id);
            return categoryDTO;
        }
        return null;
    }
    
    /**
     * 删除分类
     */
    @Transactional
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        long childCount = lambdaQuery()
                .eq(Category::getParentId, id)
                .count();
        if (childCount > 0) {
            throw new RuntimeException("请先删除子分类");
        }
        
        // 检查是否有物种
        long speciesCount = speciesMapper.selectCount(
                new LambdaQueryWrapper<Species>().eq(Species::getCategoryId, id)
        );
        if (speciesCount > 0) {
            throw new RuntimeException("请先删除该分类下的物种");
        }
        
        return removeById(id);
    }
    
    /**
     * 构建树形结构
     */
    private List<CategoryDTO> buildTree(List<Category> categories, Long parentId, Map<Long, Integer> speciesCountMap) {
        return categories.stream()
                .filter(cat -> java.util.Objects.equals(cat.getParentId(), parentId))
                .map(cat -> {
                    CategoryDTO dto = convertToDTO(cat, speciesCountMap.getOrDefault(cat.getId(), 0));
                    dto.setChildren(buildTree(categories, cat.getId(), speciesCountMap));
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 获取每个分类的物种数量
     */
    private Map<Long, Integer> getSpeciesCountMap() {
        List<Species> allSpecies = speciesMapper.selectList(new LambdaQueryWrapper<>());
        return allSpecies.stream()
                .collect(Collectors.groupingBy(
                        Species::getCategoryId,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
    }
    
    /**
     * 转换实体到DTO
     */
    private CategoryDTO convertToDTO(Category category, int speciesCount) {
        CategoryDTO dto = new CategoryDTO();
        BeanUtils.copyProperties(category, dto);
        dto.setSpeciesCount(speciesCount);
        return dto;
    }
}