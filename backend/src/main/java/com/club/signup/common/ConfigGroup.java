package com.club.signup.common;

import java.util.Arrays;
import java.util.List;

/**
 * 系统配置分组
 * <p>
 * 与前端 el-tabs 的四个标签页一一对应，枚举顺序即前端展示顺序。
 */
public enum ConfigGroup {

    SYSTEM("system", "基础系统参数"),
    SIGNUP("signup", "报名业务规则"),
    SECURITY("security", "安全策略"),
    UPLOAD("upload", "文件上传配置");

    private final String code;

    private final String label;

    ConfigGroup(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 按 code 查找分组，未知分组返回 null（由调用方决定是否报错）
     */
    public static ConfigGroup of(String code) {
        return Arrays.stream(values())
                .filter(group -> group.code.equalsIgnoreCase(code))
                .findFirst()
                .orElse(null);
    }

    /**
     * 按枚举声明顺序返回全部分组
     */
    public static List<ConfigGroup> ordered() {
        return Arrays.asList(values());
    }
}
