package com.example.cachingdemo.controller;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 缓存管理控制器
 * 提供缓存统计信息和管理功能
 */
@RestController
@RequestMapping("/api/cache")
public class CacheController {

    @Autowired
    private CacheManager cacheManager;

    /**
     * 获取所有缓存名称
     * GET /api/cache/names
     */
    @GetMapping("/names")
    public ResponseEntity<Map<String, Object>> getCacheNames() {
        Collection<String> cacheNames = cacheManager.getCacheNames();

        Map<String, Object> response = new HashMap<>();
        response.put("cacheNames", cacheNames);
        response.put("count", cacheNames.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有缓存的统计信息
     * GET /api/cache/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {
        Map<String, Map<String, Object>> statsMap = new HashMap<>();

        for (String cacheName : cacheManager.getCacheNames()) {
            org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof CaffeineCache) {
                CaffeineCache caffeineCache = (CaffeineCache) cache;
                Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();
                CacheStats stats = nativeCache.stats();

                Map<String, Object> cacheInfo = new HashMap<>();
                cacheInfo.put("请求次数", stats.requestCount());
                cacheInfo.put("命中次数", stats.hitCount());
                cacheInfo.put("未命中次数", stats.missCount());
                cacheInfo.put("命中率", String.format("%.2f%%", stats.hitRate() * 100));
                cacheInfo.put("未命中率", String.format("%.2f%%", stats.missRate() * 100));
                cacheInfo.put("加载成功次数", stats.loadSuccessCount());
                cacheInfo.put("加载失败次数", stats.loadFailureCount());
                cacheInfo.put("总加载时间(纳秒)", stats.totalLoadTime());
                cacheInfo.put("平均加载时间(纳秒)", stats.averageLoadPenalty());
                cacheInfo.put("驱逐次数", stats.evictionCount());
                cacheInfo.put("当前缓存条目数", nativeCache.estimatedSize());

                statsMap.put(cacheName, cacheInfo);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("cacheStats", statsMap);
        response.put("timestamp", new Date());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取指定缓存的统计信息
     * GET /api/cache/stats/users
     */
    @GetMapping("/stats/{cacheName}")
    public ResponseEntity<Map<String, Object>> getCacheStatsByName(@PathVariable String cacheName) {
        org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);

        if (cache == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "缓存不存在: " + cacheName);
            return ResponseEntity.notFound().build();
        }

        if (cache instanceof CaffeineCache) {
            CaffeineCache caffeineCache = (CaffeineCache) cache;
            Cache<Object, Object> nativeCache = caffeineCache.getNativeCache();
            CacheStats stats = nativeCache.stats();

            Map<String, Object> response = new HashMap<>();
            response.put("cacheName", cacheName);
            response.put("请求次数", stats.requestCount());
            response.put("命中次数", stats.hitCount());
            response.put("未命中次数", stats.missCount());
            response.put("命中率", String.format("%.2f%%", stats.hitRate() * 100));
            response.put("未命中率", String.format("%.2f%%", stats.missRate() * 100));
            response.put("加载成功次数", stats.loadSuccessCount());
            response.put("加载失败次数", stats.loadFailureCount());
            response.put("总加载时间(纳秒)", stats.totalLoadTime());
            response.put("平均加载时间(纳秒)", stats.averageLoadPenalty());
            response.put("驱逐次数", stats.evictionCount());
            response.put("当前缓存条目数", nativeCache.estimatedSize());

            return ResponseEntity.ok(response);
        }

        return ResponseEntity.ok(Collections.singletonMap("message", "该缓存不支持统计信息"));
    }

    /**
     * 清除指定缓存
     * DELETE /api/cache/{cacheName}
     */
    @DeleteMapping("/{cacheName}")
    public ResponseEntity<Map<String, Object>> clearCache(@PathVariable String cacheName) {
        org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);

        if (cache == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "缓存不存在: " + cacheName);
            return ResponseEntity.notFound().build();
        }

        cache.clear();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "缓存已清空: " + cacheName);
        response.put("cacheName", cacheName);

        return ResponseEntity.ok(response);
    }

    /**
     * 清除所有缓存
     * DELETE /api/cache
     */
    @DeleteMapping
    public ResponseEntity<Map<String, Object>> clearAllCaches() {
        Collection<String> cacheNames = cacheManager.getCacheNames();
        List<String> clearedCaches = new ArrayList<>();

        for (String cacheName : cacheNames) {
            org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
                clearedCaches.add(cacheName);
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "所有缓存已清空");
        response.put("clearedCaches", clearedCaches);
        response.put("count", clearedCaches.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取缓存配置信息
     * GET /api/cache/config
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getCacheConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("缓存实现", "Caffeine");
        config.put("过期策略", "写入后60秒过期");
        config.put("初始容量", 100);
        config.put("最大容量", 500);
        config.put("统计功能", "已启用");
        config.put("驱逐策略", "LRU (Least Recently Used)");

        Map<String, Object> response = new HashMap<>();
        response.put("cacheConfig", config);
        response.put("cacheNames", cacheManager.getCacheNames());

        return ResponseEntity.ok(response);
    }
}
