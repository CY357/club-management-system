package com.club.signup.vo;

import com.club.signup.config.ConfigMetadata;
import com.club.signup.entity.SysConfig;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 单个配置项出参
 * <p>
 * 既包含数据库中的值，也包含元数据（控件类型 / 范围 / 选项 / 是否高危），
 * 前端据此动态渲染 el-switch、el-input-number、el-select 或 el-input。
 */
@Data
public class ConfigItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String configKey;

    private String configName;

    private String configGroup;

    private String configValue;

    private String description;

    /** 控件类型：TEXT / NUMBER / SWITCH / SELECT / LIST */
    private String valueType;

    /** 数值型配置的下限 / 上限 */
    private Integer min;

    private Integer max;

    /** 下拉型配置的可选值 */
    private List<String> options;

    /** 单位（天 / 小时 / 分钟 / 次 等），仅用于展示后缀 */
    private String unit;

    /** 是否高危配置：前端保存前需二次确认 */
    private Boolean danger;

    /** 元数据中的默认值，用于「恢复默认」提示 */
    private String defaultValue;

    private LocalDateTime updateTime;

    public static ConfigItemVO of(SysConfig entity) {
        ConfigItemVO vo = new ConfigItemVO();
        vo.setConfigKey(entity.getConfigKey());
        vo.setConfigValue(entity.getConfigValue());
        vo.setConfigGroup(entity.getConfigGroup());
        vo.setConfigName(entity.getConfigName());
        vo.setDescription(entity.getDescription());
        vo.setUpdateTime(entity.getUpdateTime());

        ConfigMetadata.ConfigItem meta = ConfigMetadata.get(entity.getConfigKey());
        if (meta == null) {
            // 未登记的配置项按普通文本渲染，保证扩展性
            vo.setValueType(ConfigMetadata.ConfigType.TEXT.name());
            vo.setDanger(Boolean.FALSE);
        } else {
            vo.setValueType(meta.getType().name());
            vo.setMin(meta.getMin());
            vo.setMax(meta.getMax());
            vo.setOptions(meta.getOptions());
            vo.setUnit(meta.getUnit());
            vo.setDanger(meta.isDanger());
            vo.setDefaultValue(meta.getDefaultValue());
        }
        return vo;
    }
}
