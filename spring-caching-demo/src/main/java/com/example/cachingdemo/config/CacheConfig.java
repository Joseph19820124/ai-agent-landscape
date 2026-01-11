package com.example.cachingdemo.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.CacheResolver;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleKeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 缓存配置类
 * 配置Caffeine作为缓存实现，并设置缓存过期策略
 */
@Configuration
public class CacheConfig implements CachingConfigurer {

    /**
     * 配置缓存管理器
     */
    @Bean
    @Override
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("users", "books", "statistics");
        cacheManager.setCaffeine(Caffeine.newBuilder()
                // 设置最后一次写入或访问后60秒后过期
                .expireAfterWrite(60, TimeUnit.SECONDS)
                // 设置缓存容器的初始容量为100
                .initialCapacity(100)
                // 设置缓存最大容量为500，超过之后会按照LRU策略移除缓存项
                .maximumSize(500)
                // 记录命中率等统计信息
                .recordStats());
        return cacheManager;
    }

    /**
     * 自定义缓存key生成器
     * 默认使用SimpleKeyGenerator
     */
    @Bean
    @Override
    public KeyGenerator keyGenerator() {
        return new SimpleKeyGenerator();
    }

    /**
     * 自定义缓存错误处理器
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                System.err.println("缓存获取失败: " + exception.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException exception, org.springframework.cache.Cache cache, Object key, Object value) {
                System.err.println("缓存写入失败: " + exception.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                System.err.println("缓存清除失败: " + exception.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, org.springframework.cache.Cache cache) {
                System.err.println("缓存清空失败: " + exception.getMessage());
            }
        };
    }
}
