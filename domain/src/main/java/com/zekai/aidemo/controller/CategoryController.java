package com.zekai.aidemo.controller;

import com.zekai.aidemo.dto.CategoryDTO;
import com.zekai.aidemo.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    public Map<String, Object> getCategoryTree() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<CategoryDTO> categories = categoryService.getCategoryTree();
            result.put("code", 200);
            result.put("data", categories);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取所有分类（扁平列表）
     */
    @GetMapping
    public Map<String, Object> getAllCategories() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<CategoryDTO> categories = categoryService.getAllCategories();
            result.put("code", 200);
            result.put("data", categories);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 创建分类
     */
    @PostMapping
    public Map<String, Object> createCategory(@RequestBody CategoryDTO categoryDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            CategoryDTO category = categoryService.createCategory(categoryDTO);
            result.put("code", 200);
            result.put("data", category);
            result.put("message", "创建成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO categoryDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            CategoryDTO category = categoryService.updateCategory(id, categoryDTO);
            if (category != null) {
                result.put("code", 200);
                result.put("data", category);
                result.put("message", "更新成功");
            } else {
                result.put("code", 404);
                result.put("message", "分类不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCategory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = categoryService.deleteCategory(id);
            if (success) {
                result.put("code", 200);
                result.put("message", "删除成功");
            } else {
                result.put("code", 404);
                result.put("message", "分类不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}