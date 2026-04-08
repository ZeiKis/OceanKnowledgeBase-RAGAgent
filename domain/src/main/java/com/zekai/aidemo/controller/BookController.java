package com.zekai.aidemo.controller;


import com.zekai.aidemo.dto.BookDTO;
import com.zekai.aidemo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
    @RequestMapping("/api/books")
@CrossOrigin
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    /**
     * 获取所有电子书
     */
    @GetMapping
    public Map<String, Object> getAllBooks() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BookDTO> books = bookService.getAllBooks();
            result.put("code", 200);
            result.put("data", books);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 搜索电子书
     */
    @GetMapping("/search")
    public Map<String, Object> searchBooks(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BookDTO> books = bookService.searchBooks(keyword);
            result.put("code", 200);
            result.put("data", books);
            result.put("message", "success");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 获取电子书详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getBookDetail(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            BookDTO book = bookService.getBookDetail(id);
            if (book != null) {
                result.put("code", 200);
                result.put("data", book);
                result.put("message", "success");
            } else {
                result.put("code", 404);
                result.put("message", "电子书不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 创建电子书
     */
    @PostMapping
    public Map<String, Object> createBook(@RequestBody BookDTO bookDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            BookDTO book = bookService.createBook(bookDTO);
            result.put("code", 200);
            result.put("data", book);
            result.put("message", "创建成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新电子书
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateBook(@PathVariable Long id, @RequestBody BookDTO bookDTO) {
        Map<String, Object> result = new HashMap<>();
        try {
            BookDTO book = bookService.updateBook(id, bookDTO);
            if (book != null) {
                result.put("code", 200);
                result.put("data", book);
                result.put("message", "更新成功");
            } else {
                result.put("code", 404);
                result.put("message", "电子书不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除电子书
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteBook(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = bookService.deleteBook(id);
            if (success) {
                result.put("code", 200);
                result.put("message", "删除成功");
            } else {
                result.put("code", 404);
                result.put("message", "电子书不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("message", e.getMessage());
        }
        return result;
    }
}