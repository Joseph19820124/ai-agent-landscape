package com.example.cachingdemo.controller;

import com.example.cachingdemo.model.Book;
import com.example.cachingdemo.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书控制器
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    /**
     * 根据ID查询图书
     * GET /api/books/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBookById(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();
        Book book = bookService.getBookById(id);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("book", book);
        response.put("queryTime", duration + "ms");
        response.put("tip", "首次查询1.5秒，再次查询从缓存快速返回");

        return ResponseEntity.ok(response);
    }

    /**
     * 根据作者查询图书
     * GET /api/books/author/周志明
     */
    @GetMapping("/author/{author}")
    public ResponseEntity<Map<String, Object>> getBooksByAuthor(@PathVariable String author) {
        long startTime = System.currentTimeMillis();
        List<Book> books = bookService.getBooksByAuthor(author);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("books", books);
        response.put("count", books.size());
        response.put("queryTime", duration + "ms");

        return ResponseEntity.ok(response);
    }

    /**
     * 根据ISBN查询图书
     * GET /api/books/isbn/978-7-115-41782-0
     */
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Map<String, Object>> getBookByIsbn(@PathVariable String isbn) {
        long startTime = System.currentTimeMillis();
        Book book = bookService.getBookByIsbn(isbn);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("book", book);
        response.put("queryTime", duration + "ms");

        return ResponseEntity.ok(response);
    }

    /**
     * 查询所有图书
     * GET /api/books
     */
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    /**
     * 添加图书
     * POST /api/books
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addBook(
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam String isbn,
            @RequestParam Double price) {

        Book book = bookService.addBook(title, author, isbn, price);

        Map<String, Object> response = new HashMap<>();
        response.put("book", book);
        response.put("message", "图书已添加并加入缓存");

        return ResponseEntity.ok(response);
    }

    /**
     * 更新图书
     * PUT /api/books
     */
    @PutMapping
    public ResponseEntity<Map<String, Object>> updateBook(@RequestBody Book book) {
        Book updatedBook = bookService.updateBook(book);

        Map<String, Object> response = new HashMap<>();
        response.put("book", updatedBook);
        response.put("message", "图书已更新，缓存已同步");

        return ResponseEntity.ok(response);
    }

    /**
     * 删除图书
     * DELETE /api/books/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "图书已删除，缓存已清除");
        response.put("bookId", id);

        return ResponseEntity.ok(response);
    }

    /**
     * 清空图书缓存
     * DELETE /api/books/cache
     */
    @DeleteMapping("/cache")
    public ResponseEntity<Map<String, Object>> clearCache() {
        bookService.clearCache();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "图书缓存已全部清空");

        return ResponseEntity.ok(response);
    }
}
