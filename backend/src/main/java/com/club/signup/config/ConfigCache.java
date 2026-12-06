package com.club.signup.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.club.signup.entity.SysConfig;
import com.club.signup.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置内存缓存（Spring Cache）
 * <p>
 * 设计要点：
 * <ol>
 *   <li>{@link #getAll()} 使用 {@code @Cacheable}，缓存名 sysConfig、key 固定为 'all'，
 *       即「一次性缓存全量键值对」。配置项总量在百级以内，全量缓存比对每个 key 单独缓存更简单，
 *       也不会出现 key 维度缓存不一致的问题；</li>
 *   <li>配置修改/刷新后调用 {@link #evictAll()}（{@code @CacheEvict}）整体失效，
 *       下一次读取自动回源数据库，无需重启服务；</li>
 *   <li>缓存能力由 Spring Boot 自动配置的 ConcurrentMapCacheManager（进程内）提供，
 *       不引入 Redis 等外部依赖，符合单机部署场景；如需分布式部署，
 *       只需新增 Redis 依赖并配置 spring.cache.type=redis，本类代码无需改动。</li>
 * </ol>
 * 注意：本类的方法必须被「其他 Bean」调用才会经过缓存代理，
 * 因此不要把 {@code getAll()} 的结果通过本类内部方法二次包装（自调用会绕过代理）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigCache {

    /** 缓存名，与 @CacheEvict 保持一致 */
    public static final String CACHE_NAME = "sysConfig";

    private final SysConfigMapper sysConfigMapper;

    /**
     * 读取全量配置（缓存命中时不查库）
     *
     * @return 配置键 -> 配置值，保持数据库中的插入顺序
     */
    @Cacheable(cacheNames = CACHE_NAME, key = "'all'")
    public Map<String, String> getAll() {
        List<SysConfig> list = sysConfigMapper.selectList(
                new LambdaQueryWrapper<SysConfig>().orderByAsc(SysConfig::getId));
        Map<String, String> values = new LinkedHashMap<>(list.size());
        for (SysConfig config : list) {
            values.put(config.getConfigKey(), config.getConfigValue());
        }
        log.info("[配置缓存] 从数据库加载配置 {} 项", values.size());
        return values;
    }

    /**
     * 清空配置缓存（修改 / 手动刷新后调用）
     */
    @CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
    public void evictAll() {
        log.info("[配置缓存] 已清空，下次读取将回源数据库");
    }
}
