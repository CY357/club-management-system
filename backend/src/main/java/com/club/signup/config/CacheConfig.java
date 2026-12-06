package com.club.signup.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Cache 开关
 * <p>
 * 开启后由 Spring Boot 自动配置的 ConcurrentMapCacheManager 提供进程内缓存，
 * 用于缓存系统配置（见 {@link ConfigCache}）。
 * 未引入 Redis 依赖，单机部署零额外成本；
 * 后续需要多实例共享缓存时，引入 spring-boot-starter-data-redis 并配置
 * spring.cache.type=redis 即可，业务代码无需修改。
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
