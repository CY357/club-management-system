package com.club.signup.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统配置实体（key-value 键值对）
 * <p>
 * 一个 config_key 对应一个配置项，config_group 用于按分组批量展示与保存，
 * 业务代码不要直接查这张表，统一通过 {@link com.club.signup.util.ConfigUtils} 读取（走内存缓存）。
 */
@Data
@TableName("sys_config")
public class SysConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 配置键，全局唯一（如 system.maintenance.mode） */
    private String configKey;

    /** 配置值，统一以字符串存储，业务侧按类型转换 */
    private String configValue;

    /** 配置名称（中文，前端表单 label） */
    private String configName;

    /** 配置分组：system / signup / security / upload */
    private String configGroup;

    /** 配置说明（前端表单项下方的提示文案） */
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
