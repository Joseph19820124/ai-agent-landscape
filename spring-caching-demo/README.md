# Spring Cache 缓存演示项目

这是一个完整的Spring Boot缓存演示项目，展示了Spring Cache框架的各种注解和使用场景。

## 项目简介

本项目使用Caffeine作为缓存实现，全面演示了Spring Cache的核心功能：
- `@Cacheable` - 查询缓存
- `@CachePut` - 更新缓存
- `@CacheEvict` - 清除缓存
- `@Caching` - 组合缓存操作
- `@CacheConfig` - 类级别缓存配置

## 技术栈

- Spring Boot 3.2.1
- Spring Cache
- Caffeine Cache (高性能缓存库)
- Lombok
- Maven

## 项目结构

```
spring-caching-demo/
├── src/
│   ├── main/
│   │   ├── java/com/example/cachingdemo/
│   │   │   ├── CachingDemoApplication.java      # 主启动类
│   │   │   ├── config/
│   │   │   │   └── CacheConfig.java             # 缓存配置类
│   │   │   ├── controller/
│   │   │   │   ├── UserController.java          # 用户API控制器
│   │   │   │   ├── BookController.java          # 图书API控制器
│   │   │   │   └── CacheController.java         # 缓存管理控制器
│   │   │   ├── model/
│   │   │   │   ├── User.java                    # 用户实体
│   │   │   │   └── Book.java                    # 图书实体
│   │   │   └── service/
│   │   │       ├── UserService.java             # 用户服务(演示各种缓存注解)
│   │   │       └── BookService.java             # 图书服务
│   │   └── resources/
│   │       └── application.properties           # 应用配置
│   └── test/                                     # 测试目录
├── pom.xml                                       # Maven配置
└── README.md                                     # 项目文档
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+

### 2. 启动应用

```bash
cd spring-caching-demo
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动

### 3. 测试API

使用curl或Postman测试以下接口：

#### 用户API

**查询用户（演示@Cacheable）**
```bash
# 首次查询会很慢（2秒），再次查询会从缓存快速返回
curl http://localhost:8080/api/users/1
```

**创建用户**
```bash
curl -X POST "http://localhost:8080/api/users?username=赵六&email=zhaoliu@example.com&age=35"
```

**更新用户（演示@CachePut）**
```bash
curl -X PUT http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"id":1,"username":"张三","email":"zhangsan@example.com","age":26}'
```

**删除用户（演示@CacheEvict）**
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

**批量查询用户**
```bash
curl -X POST http://localhost:8080/api/users/batch \
  -H "Content-Type: application/json" \
  -d '[1,2,3]'
```

**多重缓存演示**
```bash
curl http://localhost:8080/api/users/1/multi-cache
```

**条件缓存演示**
```bash
curl http://localhost:8080/api/users/1/conditional
```

**复合key演示**
```bash
curl http://localhost:8080/api/users/1/email/zhangsan@example.com
```

#### 图书API

**查询图书**
```bash
curl http://localhost:8080/api/books/1
```

**根据作者查询**
```bash
curl http://localhost:8080/api/books/author/周志明
```

**根据ISBN查询**
```bash
curl http://localhost:8080/api/books/isbn/978-7-115-41782-0
```

**添加图书**
```bash
curl -X POST "http://localhost:8080/api/books?title=设计模式&author=GoF&isbn=978-0-201-63361-0&price=79.0"
```

**更新图书**
```bash
curl -X PUT http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"id":1,"title":"Spring实战(第6版)","author":"Craig Walls","isbn":"978-7-115-41782-0","price":99.0}'
```

**删除图书**
```bash
curl -X DELETE http://localhost:8080/api/books/1
```

#### 缓存管理API

**查看所有缓存名称**
```bash
curl http://localhost:8080/api/cache/names
```

**查看所有缓存统计信息**
```bash
curl http://localhost:8080/api/cache/stats
```

**查看特定缓存统计信息**
```bash
curl http://localhost:8080/api/cache/stats/users
```

**查看缓存配置**
```bash
curl http://localhost:8080/api/cache/config
```

**清除特定缓存**
```bash
curl -X DELETE http://localhost:8080/api/cache/users
```

**清除所有缓存**
```bash
curl -X DELETE http://localhost:8080/api/cache
```

## 核心注解详解

### @Cacheable

用于查询方法，首次调用时执行方法并缓存结果，后续调用直接从缓存返回。

```java
@Cacheable(key = "#id", unless = "#result == null")
public User getUserById(Long id) {
    // 查询数据库...
}
```

**关键属性：**
- `key`: 缓存key，支持SpEL表达式
- `condition`: 满足条件才缓存
- `unless`: 满足条件不缓存
- `cacheNames`: 缓存名称

### @CachePut

用于更新方法，无论是否有缓存，都执行方法并更新缓存。

```java
@CachePut(key = "#user.id")
public User updateUser(User user) {
    // 更新数据库...
    return user;
}
```

### @CacheEvict

用于删除方法，执行后清除指定的缓存。

```java
@CacheEvict(key = "#id")
public void deleteUser(Long id) {
    // 删除数据库记录...
}

@CacheEvict(allEntries = true)
public void deleteAllUsers() {
    // 清空所有缓存...
}
```

**关键属性：**
- `allEntries`: true时清除所有缓存
- `beforeInvocation`: true时在方法执行前清除缓存

### @Caching

组合使用多个缓存注解。

```java
@Caching(
    cacheable = {
        @Cacheable(key = "#id")
    },
    put = {
        @CachePut(key = "#result.username")
    }
)
public User getUserWithMultipleCache(Long id) {
    // 查询用户...
}
```

### @CacheConfig

类级别的缓存配置，统一管理缓存名称。

```java
@Service
@CacheConfig(cacheNames = "users")
public class UserService {
    // 所有方法默认使用 "users" 缓存空间
}
```

## 缓存配置说明

### Caffeine缓存配置

在 `CacheConfig.java` 中配置：

```java
Caffeine.newBuilder()
    .expireAfterWrite(60, TimeUnit.SECONDS)  // 写入后60秒过期
    .initialCapacity(100)                     // 初始容量100
    .maximumSize(500)                         // 最大容量500
    .recordStats()                            // 记录统计信息
```

### 缓存策略

- **过期策略**: 写入后60秒自动过期
- **驱逐策略**: LRU (Least Recently Used)
- **最大容量**: 500条记录
- **统计功能**: 已启用，可查看命中率等指标

## 测试缓存效果

### 1. 测试查询缓存

```bash
# 第一次查询 - 慢（约2秒）
curl http://localhost:8080/api/users/1

# 第二次查询 - 快（从缓存返回）
curl http://localhost:8080/api/users/1

# 查看缓存统计
curl http://localhost:8080/api/cache/stats/users
```

### 2. 测试更新缓存

```bash
# 更新用户
curl -X PUT http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"id":1,"username":"张三","email":"zhangsan_new@example.com","age":26}'

# 再次查询，会得到更新后的数据
curl http://localhost:8080/api/users/1
```

### 3. 测试清除缓存

```bash
# 删除用户
curl -X DELETE http://localhost:8080/api/users/1

# 再次查询，缓存已清除，重新从数据库查询
curl http://localhost:8080/api/users/1
```

### 4. 测试缓存统计

```bash
# 执行多次查询操作
curl http://localhost:8080/api/users/1
curl http://localhost:8080/api/users/2
curl http://localhost:8080/api/users/1
curl http://localhost:8080/api/users/3

# 查看统计信息
curl http://localhost:8080/api/cache/stats/users
```

统计信息包含：
- 请求次数
- 命中次数/未命中次数
- 命中率/未命中率
- 加载时间
- 驱逐次数
- 当前缓存条目数

## 常见使用场景

### 场景1: 热点数据查询

适合频繁查询但不经常变化的数据，如：
- 用户基本信息
- 商品详情
- 配置信息

```java
@Cacheable(key = "#id")
public User getUserById(Long id) {
    return userRepository.findById(id);
}
```

### 场景2: 条件缓存

只缓存满足特定条件的数据：

```java
@Cacheable(key = "#id", condition = "#id > 0", unless = "#result == null")
public User getUser(Long id) {
    return userRepository.findById(id);
}
```

### 场景3: 组合key

使用多个参数作为缓存key：

```java
@Cacheable(key = "#userId + '_' + #productId")
public Order getOrder(Long userId, Long productId) {
    return orderRepository.findByUserAndProduct(userId, productId);
}
```

### 场景4: 级联更新

更新数据时同步更新多个缓存：

```java
@Caching(
    put = {
        @CachePut(key = "#user.id"),
        @CachePut(key = "#user.username")
    }
)
public User updateUser(User user) {
    return userRepository.save(user);
}
```

### 场景5: 定时清理

使用`@CacheEvict`配合定时任务清理缓存：

```java
@Scheduled(fixedRate = 3600000) // 每小时执行
@CacheEvict(allEntries = true)
public void clearCache() {
    // 清理缓存
}
```

## 最佳实践

### 1. 选择合适的缓存key

- 使用业务唯一标识作为key
- 避免使用对象作为key（序列化开销）
- 使用SpEL表达式简化key生成

### 2. 设置合理的过期时间

- 根据数据更新频率设置过期时间
- 热点数据可以设置较长过期时间
- 经常变化的数据设置较短过期时间

### 3. 控制缓存大小

- 设置最大容量避免内存溢出
- 使用LRU策略自动清理不常用数据

### 4. 监控缓存效果

- 定期查看缓存命中率
- 根据命中率调整缓存策略
- 关注缓存大小和驱逐次数

### 5. 处理缓存一致性

- 更新数据时同步更新缓存
- 删除数据时清除相关缓存
- 避免缓存雪崩和穿透

### 6. 异常处理

- 配置CacheErrorHandler处理缓存异常
- 缓存失败不应影响业务逻辑
- 记录缓存异常日志便于排查

## 性能对比

### 无缓存场景
```
第1次查询: 2000ms
第2次查询: 2000ms
第3次查询: 2000ms
```

### 有缓存场景
```
第1次查询: 2000ms (数据库查询)
第2次查询: <10ms  (缓存命中)
第3次查询: <10ms  (缓存命中)
```

性能提升超过200倍！

## 扩展建议

### 1. 集成Redis

生产环境建议使用Redis作为分布式缓存：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

### 2. 多级缓存

结合本地缓存和分布式缓存：
- L1: Caffeine (本地缓存，速度快)
- L2: Redis (分布式缓存，共享)

### 3. 缓存预热

应用启动时加载热点数据到缓存。

### 4. 缓存降级

缓存服务不可用时的降级策略。

## 常见问题

### Q1: 缓存不生效？

检查以下几点：
1. 是否添加了`@EnableCaching`注解
2. 方法是否是public
3. 是否通过代理调用（内部调用不会触发缓存）

### Q2: 如何调试缓存？

1. 开启DEBUG日志：`logging.level.org.springframework.cache=DEBUG`
2. 在方法中添加日志输出
3. 使用缓存统计API查看命中率

### Q3: 缓存占用内存过大？

1. 减小maximumSize配置
2. 缩短过期时间
3. 使用弱引用或软引用

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提Issue。
