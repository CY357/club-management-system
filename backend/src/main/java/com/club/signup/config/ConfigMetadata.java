package com.club.signup.config;

import com.club.signup.common.ConfigGroup;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 配置项元数据注册表
 * <p>
 * 数据库只存「键、值、名称、分组、说明」，而「控件类型、取值范围、可选值、是否高危」
 * 这类与展示/校验相关的信息集中在本类定义，好处是：
 * <ol>
 *   <li>后端做参数合法性校验时不用把规则散落到各处；</li>
 *   <li>前端直接拿到 type / min / max / options 即可渲染 el-switch、el-input-number、el-select；</li>
 *   <li>新增配置项只需在这里登记一条 + 数据库插入初始值，无需改前端代码。</li>
 * </ol>
 * 未登记的 key 按普通文本处理（保持向后兼容）。
 */
public final class ConfigMetadata {

    /** 配置值控件类型 */
    public enum ConfigType {
        /** 普通文本 */
        TEXT,
        /** 整数，需配合 min / max */
        NUMBER,
        /** 开关，值只能是 0 / 1 */
        SWITCH,
        /** 下拉单选，需配合 options */
        SELECT,
        /** 逗号分隔列表 */
        LIST
    }

    /** 单个配置项的定义 */
    public static class ConfigItem {

        private final String key;
        private final ConfigType type;
        private final String defaultValue;
        private final Integer min;
        private final Integer max;
        private final List<String> options;
        private final String unit;
        private final boolean danger;

        public ConfigItem(String key, ConfigType type, String defaultValue) {
            this(key, type, defaultValue, null, null, null, null, false);
        }

        public ConfigItem(String key, ConfigType type, String defaultValue,
                          Integer min, Integer max, String unit, boolean danger) {
            this(key, type, defaultValue, min, max, null, unit, danger);
        }

        public ConfigItem(String key, ConfigType type, String defaultValue, List<String> options) {
            this(key, type, defaultValue, null, null, options, null, false);
        }

        private ConfigItem(String key, ConfigType type, String defaultValue,
                           Integer min, Integer max, List<String> options, String unit, boolean danger) {
            this.key = key;
            this.type = type;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.options = options;
            this.unit = unit;
            this.danger = danger;
        }

        public String getKey() {
            return key;
        }

        public ConfigType getType() {
            return type;
        }

        public String getDefaultValue() {
            return defaultValue;
        }

        public Integer getMin() {
            return min;
        }

        public Integer getMax() {
            return max;
        }

        public List<String> getOptions() {
            return options;
        }

        public String getUnit() {
            return unit;
        }

        public boolean isDanger() {
            return danger;
        }
    }

    private static final Map<String, ConfigItem> REGISTRY = new LinkedHashMap<>();

    private static final List<String> TERM_OPTIONS = Arrays.asList("春", "秋");

    static {
        /* ---------- (1) 基础系统参数 ---------- */
        registry(new ConfigItem("system.name", ConfigType.TEXT, "高校社团活动报名管理系统"));
        registry(new ConfigItem("system.school", ConfigType.TEXT, "示范大学"));
        registry(new ConfigItem("system.footer.icp", ConfigType.TEXT, "京ICP备2024000000号"));
        registry(new ConfigItem("system.academic.year", ConfigType.TEXT, "2025-2026"));
        registry(new ConfigItem("system.academic.term", ConfigType.SELECT, "秋", TERM_OPTIONS));
        registry(new ConfigItem("system.register.enabled", ConfigType.SWITCH, "1"));
        registry(new ConfigItem("system.activity.audit.enabled", ConfigType.SWITCH, "1"));
        // 维护模式属于高危配置：前端保存前需二次确认
        registry(new ConfigItem("system.maintenance.mode", ConfigType.SWITCH, "0", null, null, null, true));

        /* ---------- (2) 报名业务规则 ---------- */
        registry(new ConfigItem("signup.advance.days", ConfigType.NUMBER, "7", 0, 60, "天", false));
        registry(new ConfigItem("signup.cancel.deadline.hours", ConfigType.NUMBER, "24", 0, 168, "小时", false));
        registry(new ConfigItem("signup.max.concurrent", ConfigType.NUMBER, "5", 0, 20, "个", false));
        registry(new ConfigItem("signup.checkin.duration.minutes", ConfigType.NUMBER, "60", 5, 240, "分钟", false));
        registry(new ConfigItem("signup.late.threshold.minutes", ConfigType.NUMBER, "15", 0, 120, "分钟", false));
        registry(new ConfigItem("signup.waitlist.enabled", ConfigType.SWITCH, "0"));

        /* ---------- (3) 安全策略 ---------- */
        registry(new ConfigItem("security.password.min.length", ConfigType.NUMBER, "6", 6, 32, "位", false));
        registry(new ConfigItem("security.password.require.digit", ConfigType.SWITCH, "1"));
        registry(new ConfigItem("security.password.require.special", ConfigType.SWITCH, "0"));
        registry(new ConfigItem("security.login.fail.lock.count", ConfigType.NUMBER, "5", 3, 10, "次", false));
        registry(new ConfigItem("security.login.lock.minutes", ConfigType.NUMBER, "30", 1, 1440, "分钟", false));
        registry(new ConfigItem("security.jwt.expire.hours", ConfigType.NUMBER, "12", 1, 72, "小时", false));
        registry(new ConfigItem("security.signup.rate.limit", ConfigType.NUMBER, "30", 1, 120, "次/分钟", false));

        /* ---------- (4) 文件上传配置 ---------- */
        registry(new ConfigItem("upload.image.max.size.mb", ConfigType.NUMBER, "5", 1, 20, "MB", false));
        registry(new ConfigItem("upload.image.allow.types", ConfigType.LIST, "jpg,jpeg,png,gif,webp"));
        registry(new ConfigItem("upload.path.prefix", ConfigType.TEXT, "/uploads/activity"));
    }

    private ConfigMetadata() {
    }

    private static void registry(ConfigItem item) {
        REGISTRY.put(item.getKey(), item);
    }

    /**
     * 查询配置项元数据，未登记返回 null（调用方按文本类型兜底）
     */
    public static ConfigItem get(String key) {
        return REGISTRY.get(key);
    }

    /**
     * 全量元数据（只读）
     */
    public static Map<String, ConfigItem> all() {
        return Collections.unmodifiableMap(REGISTRY);
    }
}
