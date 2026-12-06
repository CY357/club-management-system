package com.club.signup.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动报名实体（对应 activity_signup 表）
 * <p>
 * 该表<b>没有</b> deleted 逻辑删除字段，唯一索引 uk_signup_activity_user(activity_id, user_id)
 * 对所有状态的记录都生效。因此「取消后重新报名」不能再次 INSERT，只能把原记录的
 * status 从「已取消」条件更新回「待审核 / 已通过」，否则会命中唯一索引。
 */
@Data
@TableName("activity_signup")
public class ActivitySignup implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 报名用户ID */
    private Long userId;

    /** 状态：0待审核 1已通过 2已取消 3已签到，见 SignupStatus */
    private Integer status;

    /** 报名备注（学生填写） */
    private String applyRemark;

    /** 审核意见（社长填写） */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 签到时间 */
    private LocalDateTime signTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
