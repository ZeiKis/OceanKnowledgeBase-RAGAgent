package com.zekai.aidemo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zekai.aidemo.dto.BookDTO;
import com.zekai.aidemo.entity.Book;
import com.zekai.aidemo.mapper.BookMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService extends ServiceImpl<BookMapper, Book> {
    
    /**
     * 获取所有电子书
     */
    public List<BookDTO> getAllBooks() {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getStatus, 1)
               .orderByDesc(Book::getCreatedAt);
        
        return list(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 搜索电子书
     */
    public List<BookDTO> searchBooks(String keyword) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Book::getStatus, 1)
               .and(w -> w.like(Book::getTitle, keyword)
                         .or()
                         .like(Book::getAuthor, keyword)
                         .or()
                         .like(Book::getDescription, keyword))
               .orderByDesc(Book::getCreatedAt);
        
        return list(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取电子书详情
     */
    public BookDTO getBookDetail(Long id) {
        Book book = getById(id);
        if (book != null) {
            // 增加阅读量
            baseMapper.incrementViews(id);
            return convertToDTO(book);
        }
        return null;
    }
    
    /**
     * 创建电子书
     */
    @Transactional
    public BookDTO createBook(BookDTO bookDTO) {
        Book book = new Book();
        BeanUtils.copyProperties(bookDTO, book);
        book.setStatus(1);
        book.setViews(0);
        save(book);
        bookDTO.setId(book.getId());
        return bookDTO;
    }
    
    /**
     * 更新电子书
     */
    @Transactional
    public BookDTO updateBook(Long id, BookDTO bookDTO) {
        Book book = getById(id);
        if (book != null) {
            BeanUtils.copyProperties(bookDTO, book, "id", "views", "status");
            updateById(book);
            bookDTO.setId(id);
            return bookDTO;
        }
        return null;
    }
    
    /**
     * 删除电子书
     */
    @Transactional
    public boolean deleteBook(Long id) {
        return removeById(id);
    }
    
    /**
     * 转换实体到DTO
     */
    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        BeanUtils.copyProperties(book, dto);
        return dto;
    }
}