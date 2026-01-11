package com.example.cachingdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Spring Boot缓存演示应用
 *
 * @EnableCaching 注解用于启用Spring的缓存功能
 */
@SpringBootApplication
@EnableCaching
public class CachingDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CachingDemoApplication.class, args);
        System.out.println("========================================");
        System.out.println("Spring Caching Demo 应用启动成功!");
        System.out.println("访问 http://localhost:8080 进行测试");
        System.out.println("========================================");
    }
}
