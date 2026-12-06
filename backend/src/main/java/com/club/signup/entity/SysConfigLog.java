package com.club.signup.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统配置变更日志
 * <p>
 * 每次修改配置都会写一条记录：谁（操作人 + ID）、改了哪一项、改前值、改后值、来源 IP。
 * 便于答辩演示与线上问题追溯。
 */
@Data
@TableName("sys_config_log")
public class SysConfigLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String configKey;

    private String configName;

    private String oldValue;

    private String newValue;

    private Long operatorId;

    private String operatorName;

    /** 操作来源 IP */
    private String ip;

    private LocalDateTime createTime;
}
