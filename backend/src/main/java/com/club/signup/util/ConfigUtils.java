package com.club.signup.util;

import com.club.signup.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统配置读取工具类
 * <p>
 * 业务代码读取配置的<b>唯一入口</b>，禁止在 Service / Controller 中直接调用 SysConfigMapper 查表：
 * <pre>
 * // 推荐
 * if (configUtils.getBoolean("system.maintenance.mode", false)) { ... }
 *
 * // 禁止
 * sysConfigMapper.selectOne(...);
 * </pre>
 * 读取链路：ConfigUtils → SysConfigService.getValue → ConfigCache.getAll（Spring Cache）
 * → 缓存命中直接返回，未命中才查数据库，因此高频读取不会给数据库带来压力。
 * <p>
 * 类型转换失败或配置缺失时统一回落到调用方传入的默认值，并打印告警日志，不抛异常，
 * 避免“配置写错导致整个业务不可用”。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigUtils {

    private final SysConfigService sysConfigService;

    /** 读取字符串配置，缺省返回 null */
    public String getString(String key) {
        return getString(key, null);
    }

    /** 读取字符串配置，缺失或为空时返回默认值 */
    public String getString(String key, String defaultValue) {
        String value = sysConfigService.getValue(key, defaultValue);
        return StringUtils.hasText(value) ? value.trim() : defaultValue;
    }

    /** 读取整数配置 */
    public int getInt(String key, int defaultValue) {
        return (int) getLong(key, defaultValue);
    }

    /** 读取长整数配置 */
    public long getLong(String key, long defaultValue) {
        String value = getString(key, null);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            log.warn("[配置] 键 {} 的值 {} 不是合法整数，回落到默认值 {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    /** 读取浮点配置 */
    public double getDouble(String key, double defaultValue) {
        String value = getString(key, null);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            log.warn("[配置] 键 {} 的值 {} 不是合法数值，回落到默认值 {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    /**
     * 读取开关配置：约定 1 = 开启、0 = 关闭
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key, null);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        String normalized = value.trim();
        if ("1".equals(normalized) || "true".equalsIgnoreCase(normalized)) {
            return true;
        }
        if ("0".equals(normalized) || "false".equalsIgnoreCase(normalized)) {
            return false;
        }
        log.warn("[配置] 键 {} 的值 {} 不是合法开关值（应为 0/1），回落到默认值 {}", key, value, defaultValue);
        return defaultValue;
    }

    /**
     * 读取逗号分隔列表配置（如允许上传的图片格式）
     */
    public List<String> getList(String key, List<String> defaultValue) {
        String value = getString(key, null);
        if (!StringUtils.hasText(value)) {
            return defaultValue == null ? Collections.emptyList() : defaultValue;
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
    }
}
