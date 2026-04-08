package com.zekai.aidemo.controller;

import com.zekai.aidemo.dto.SpeciesDTO;
import com.zekai.aidemo.service.SpeciesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/species")
@CrossOrigin
public class SpeciesController {
    
    @Autowired
    private SpeciesService speciesService;
    
    /**
     * 获取所有物种
     */
    @GetMapping
    public Map<String, Object> getAllSpecies() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SpeciesDTO> species = speciesService.getAllSpecies();
            result.put("code", 200);
            result.put("data", species);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 根据分类获取物种
     */
    @GetMapping("/category/{categoryId}")
    public Map<String, Object> getSpeciesByCategory(@PathVariable Long categoryId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SpeciesDTO> species = speciesService.getSpeciesByCategory(categoryId);
            result.put("code", 200);
            result.put("data", species);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 搜索物种
     */
    @GetMapping("/search")
    public Map<String, Object> searchSpecies(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<SpeciesDTO> species = speciesService.searchSpecies(keyword);
            result.put("code", 200);
            result.put("data", species);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 创建物种
     */
    @PostMapping
    public Map<String, Object> createSpecies(@RequestBody SpeciesDTO speciesDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            SpeciesDTO species = speciesService.createSpecies(speciesDTO);
            result.put("code", 200);
            result.put("data", species);
            result.put("message", "创建成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新物种
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateSpecies(@PathVariable Long id, @RequestBody SpeciesDTO speciesDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            SpeciesDTO species = speciesService.updateSpecies(id, speciesDTO);
            if (species != null) {
                result.put("code", 200);
                result.put("data", species);
                result.put("message", "更新成功");
            } else {
                result.put("code", 404);
                result.put("message", "物种不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除物种
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteSpecies(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = speciesService.deleteSpecies(id);
            if (success) {
                result.put("code", 200);
                result.put("message", "删除成功");
            } else {
                result.put("code", 404);
                result.put("message", "物种不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}