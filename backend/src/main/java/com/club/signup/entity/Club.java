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
 * 社团实体
 */
@Data
@TableName("club")
public class Club implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 社团名称 */
    private String name;

    private String logo;

    /** 社团类别 */
    private String category;

    /** 社团简介 */
    private String intro;

    /** 社长用户ID */
    private Long presidentId;

    /** 社长姓名（冗余字段） */
    private String presidentName;

    /** 社团成员数 */
    private Integer memberCount;

    /** 状态：0待审核 1已通过 2已驳回 */
    private Integer status;

    private String rejectReason;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
