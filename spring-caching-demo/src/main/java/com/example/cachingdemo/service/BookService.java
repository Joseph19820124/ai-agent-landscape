package com.example.cachingdemo.service;

import com.example.cachingdemo.model.Book;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 图书服务类 - 演示不同场景下的缓存使用
 */
@Service
@CacheConfig(cacheNames = "books")
public class BookService {

    private final Map<Long, Book> bookDatabase = new ConcurrentHashMap<>();

    public BookService() {
        // 初始化测试数据
        bookDatabase.put(1L, new Book(1L, "Spring实战", "Craig Walls", "978-7-115-41782-0", 89.0));
        bookDatabase.put(2L, new Book(2L, "深入理解Java虚拟机", "周志明", "978-7-111-42259-4", 99.0));
        bookDatabase.put(3L, new Book(3L, "Effective Java", "Joshua Bloch", "978-0-13-468599-1", 79.0));
    }

    /**
     * 根据ID查询图书
     */
    @Cacheable(key = "#id")
    public Book getBookById(Long id) {
        System.out.println("查询图书: " + id);
        try {
            Thread.sleep(1500); // 模拟延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return bookDatabase.get(id);
    }

    /**
     * 根据作者查询图书列表
     */
    @Cacheable(key = "'author:' + #author")
    public List<Book> getBooksByAuthor(String author) {
        System.out.println("根据作者查询图书: " + author);
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return bookDatabase.values().stream()
                .filter(book -> book.getAuthor().equals(author))
                .collect(Collectors.toList());
    }

    /**
     * 根据ISBN查询图书
     */
    @Cacheable(key = "'isbn:' + #isbn")
    public Book getBookByIsbn(String isbn) {
        System.out.println("根据ISBN查询图书: " + isbn);
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return bookDatabase.values().stream()
                .filter(book -> book.getIsbn().equals(isbn))
                .findFirst()
                .orElse(null);
    }

    /**
     * 更新图书信息
     */
    @CachePut(key = "#book.id")
    public Book updateBook(Book book) {
        System.out.println("更新图书: " + book.getId());
        bookDatabase.put(book.getId(), book);
        return book;
    }

    /**
     * 添加新图书
     */
    @CachePut(key = "#result.id")
    public Book addBook(String title, String author, String isbn, Double price) {
        System.out.println("添加图书: " + title);
        Long id = (long) (bookDatabase.size() + 1);
        Book book = new Book(id, title, author, isbn, price);
        bookDatabase.put(id, book);
        return book;
    }

    /**
     * 删除图书
     */
    @CacheEvict(key = "#id")
    public void deleteBook(Long id) {
        System.out.println("删除图书: " + id);
        bookDatabase.remove(id);
    }

    /**
     * 查询所有图书（不缓存）
     */
    public List<Book> getAllBooks() {
        System.out.println("查询所有图书");
        return new ArrayList<>(bookDatabase.values());
    }

    /**
     * 清空所有图书缓存
     */
    @CacheEvict(allEntries = true)
    public void clearCache() {
        System.out.println("清空图书缓存");
    }
}
