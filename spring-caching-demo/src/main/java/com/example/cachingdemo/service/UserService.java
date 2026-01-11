package com.example.cachingdemo.service;

import com.example.cachingdemo.model.User;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务类 - 演示Spring Cache的各种注解
 */
@Service
@CacheConfig(cacheNames = "users") // 统一配置该类的缓存名称
public class UserService {

    // 模拟数据库
    private final Map<Long, User> userDatabase = new ConcurrentHashMap<>();

    public UserService() {
        // 初始化一些测试数据
        userDatabase.put(1L, new User(1L, "张三", "zhangsan@example.com", 25));
        userDatabase.put(2L, new User(2L, "李四", "lisi@example.com", 30));
        userDatabase.put(3L, new User(3L, "王五", "wangwu@example.com", 28));
    }

    /**
     * @Cacheable - 缓存方法的返回结果
     * 首次调用时执行方法并缓存结果，后续调用直接从缓存返回
     *
     * key: 缓存的key，支持SpEL表达式
     * unless: 当返回值为null时不缓存
     */
    @Cacheable(key = "#id", unless = "#result == null")
    public User getUserById(Long id) {
        System.out.println("从数据库查询用户: " + id);
        simulateSlowService(); // 模拟数据库查询延迟
        return userDatabase.get(id);
    }

    /**
     * @Cacheable with condition - 条件缓存
     * 只有当id大于0时才缓存
     */
    @Cacheable(key = "#id", condition = "#id > 0")
    public User getUserByIdWithCondition(Long id) {
        System.out.println("条件查询用户: " + id);
        simulateSlowService();
        return userDatabase.get(id);
    }

    /**
     * @CachePut - 更新缓存
     * 无论是否有缓存，都会执行方法，并将返回值更新到缓存
     * 常用于更新操作
     */
    @CachePut(key = "#user.id")
    public User updateUser(User user) {
        System.out.println("更新用户: " + user.getId());
        user.setCreatedAt(LocalDateTime.now());
        userDatabase.put(user.getId(), user);
        return user;
    }

    /**
     * @CacheEvict - 清除缓存
     * 执行方法后清除指定的缓存
     *
     * key: 指定要清除的缓存key
     */
    @CacheEvict(key = "#id")
    public void deleteUser(Long id) {
        System.out.println("删除用户: " + id);
        userDatabase.remove(id);
    }

    /**
     * @CacheEvict with allEntries - 清除所有缓存
     * allEntries = true 表示清除该缓存空间下的所有缓存
     */
    @CacheEvict(allEntries = true)
    public void deleteAllUsers() {
        System.out.println("清空所有用户");
        userDatabase.clear();
    }

    /**
     * @CacheEvict with beforeInvocation - 方法执行前清除缓存
     * beforeInvocation = true 在方法执行前清除缓存（默认是false，方法执行后清除）
     * 这样即使方法抛出异常，缓存也会被清除
     */
    @CacheEvict(key = "#id", beforeInvocation = true)
    public void deleteUserBeforeInvocation(Long id) {
        System.out.println("方法执行前清除缓存: " + id);
        userDatabase.remove(id);
    }

    /**
     * @Caching - 组合多个缓存操作
     * 可以同时使用多个缓存注解
     */
    @Caching(
        cacheable = {
            @Cacheable(key = "#id")
        },
        put = {
            @CachePut(key = "#result.username", condition = "#result != null")
        }
    )
    public User getUserWithMultipleCache(Long id) {
        System.out.println("多重缓存查询用户: " + id);
        simulateSlowService();
        return userDatabase.get(id);
    }

    /**
     * 根据用户名查询（演示不同的key）
     */
    @Cacheable(key = "#username")
    public User getUserByUsername(String username) {
        System.out.println("根据用户名查询: " + username);
        simulateSlowService();
        return userDatabase.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    /**
     * 获取所有用户（不使用缓存）
     */
    public List<User> getAllUsers() {
        System.out.println("查询所有用户（不使用缓存）");
        return new ArrayList<>(userDatabase.values());
    }

    /**
     * 创建新用户
     */
    @CachePut(key = "#result.id", condition = "#result != null")
    public User createUser(String username, String email, Integer age) {
        System.out.println("创建新用户: " + username);
        Long id = (long) (userDatabase.size() + 1);
        User user = new User(id, username, email, age);
        userDatabase.put(id, user);
        return user;
    }

    /**
     * 自定义key生成器示例
     * 使用复合key: userId + email
     */
    @Cacheable(key = "#id + '_' + #email")
    public User getUserByIdAndEmail(Long id, String email) {
        System.out.println("根据ID和Email查询: " + id + ", " + email);
        simulateSlowService();
        User user = userDatabase.get(id);
        if (user != null && user.getEmail().equals(email)) {
            return user;
        }
        return null;
    }

    /**
     * 批量查询用户
     */
    @Cacheable(key = "#ids.toString()")
    public List<User> getUsersByIds(List<Long> ids) {
        System.out.println("批量查询用户: " + ids);
        simulateSlowService();
        List<User> users = new ArrayList<>();
        for (Long id : ids) {
            User user = userDatabase.get(id);
            if (user != null) {
                users.add(user);
            }
        }
        return users;
    }

    /**
     * 模拟慢速服务（数据库查询延迟）
     */
    private void simulateSlowService() {
        try {
            Thread.sleep(2000); // 模拟2秒延迟
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
