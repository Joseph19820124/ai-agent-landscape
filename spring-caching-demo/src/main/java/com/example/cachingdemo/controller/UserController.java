package com.example.cachingdemo.controller;

import com.example.cachingdemo.model.User;
import com.example.cachingdemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器 - 提供RESTful API接口
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 根据ID查询用户（演示@Cacheable）
     * GET /api/users/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();
        User user = userService.getUserById(id);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("queryTime", duration + "ms");
        response.put("tip", "首次查询会较慢（2秒），再次查询会从缓存返回（快速）");

        return ResponseEntity.ok(response);
    }

    /**
     * 根据用户名查询用户
     * GET /api/users/username/张三
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<Map<String, Object>> getUserByUsername(@PathVariable String username) {
        long startTime = System.currentTimeMillis();
        User user = userService.getUserByUsername(username);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("queryTime", duration + "ms");

        return ResponseEntity.ok(response);
    }

    /**
     * 更新用户（演示@CachePut）
     * PUT /api/users
     */
    @PutMapping
    public ResponseEntity<Map<String, Object>> updateUser(@RequestBody User user) {
        User updatedUser = userService.updateUser(user);

        Map<String, Object> response = new HashMap<>();
        response.put("user", updatedUser);
        response.put("message", "用户已更新，缓存已同步更新");

        return ResponseEntity.ok(response);
    }

    /**
     * 创建用户
     * POST /api/users
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam Integer age) {

        User user = userService.createUser(username, email, age);

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("message", "用户已创建并加入缓存");

        return ResponseEntity.ok(response);
    }

    /**
     * 删除用户（演示@CacheEvict）
     * DELETE /api/users/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "用户已删除，缓存已清除");
        response.put("userId", id);

        return ResponseEntity.ok(response);
    }

    /**
     * 删除所有用户（演示@CacheEvict allEntries）
     * DELETE /api/users
     */
    @DeleteMapping
    public ResponseEntity<Map<String, Object>> deleteAllUsers() {
        userService.deleteAllUsers();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "所有用户已删除，所有缓存已清除");

        return ResponseEntity.ok(response);
    }

    /**
     * 查询所有用户（不使用缓存）
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * 批量查询用户
     * POST /api/users/batch
     */
    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> getUsersByIds(@RequestBody List<Long> ids) {
        long startTime = System.currentTimeMillis();
        List<User> users = userService.getUsersByIds(ids);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("users", users);
        response.put("queryTime", duration + "ms");

        return ResponseEntity.ok(response);
    }

    /**
     * 演示多重缓存
     * GET /api/users/1/multi-cache
     */
    @GetMapping("/{id}/multi-cache")
    public ResponseEntity<Map<String, Object>> getUserWithMultipleCache(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();
        User user = userService.getUserWithMultipleCache(id);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("queryTime", duration + "ms");
        response.put("tip", "此接口使用了@Caching注解，同时缓存了ID和用户名两个key");

        return ResponseEntity.ok(response);
    }

    /**
     * 条件缓存演示
     * GET /api/users/1/conditional
     */
    @GetMapping("/{id}/conditional")
    public ResponseEntity<Map<String, Object>> getUserByIdWithCondition(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();
        User user = userService.getUserByIdWithCondition(id);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("queryTime", duration + "ms");
        response.put("tip", "只有当id > 0时才会缓存结果");

        return ResponseEntity.ok(response);
    }

    /**
     * 复合key查询演示
     * GET /api/users/1/email/zhangsan@example.com
     */
    @GetMapping("/{id}/email/{email}")
    public ResponseEntity<Map<String, Object>> getUserByIdAndEmail(
            @PathVariable Long id,
            @PathVariable String email) {

        long startTime = System.currentTimeMillis();
        User user = userService.getUserByIdAndEmail(id, email);
        long duration = System.currentTimeMillis() - startTime;

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("queryTime", duration + "ms");
        response.put("cacheKey", id + "_" + email);
        response.put("tip", "使用复合key: userId + email");

        return ResponseEntity.ok(response);
    }
}
