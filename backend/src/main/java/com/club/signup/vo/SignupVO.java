package com.club.signup.vo;

import com.club.signup.common.SignupStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报名记录出参（学生端「我的报名」、社长端报名名单、管理员端全校报名共用）
 * <p>
 * 同时带上活动与报名人信息，避免前端为每条记录再发一次详情请求。
 */
@Data
public class SignupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 报名ID */
    private Long id;

    private Long activityId;

    /** 活动标题 */
    private String activityTitle;

    private Long clubId;

    /** 社团名称 */
    private String clubName;

    /** 活动地点 */
    private String location;

    /** 活动开始 / 结束时间 */
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    /** 报名开始 / 截止时间 */
    private LocalDateTime signupStartTime;

    private LocalDateTime signupEndTime;

    /** 报名是否需要审核：0否 1是 */
    private Integer needAudit;

    /** 报名状态：0待审核 1已通过 2已取消 3已签到 */
    private Integer status;

    /** 报名人信息 */
    private Long userId;

    private String username;

    private String realName;

    private String studentNo;

    private String college;

    private String phone;

    /** 报名备注 */
    private String applyRemark;

    /** 审核意见 */
    private String auditRemark;

    private LocalDateTime auditTime;

    /** 签到时间 */
    private LocalDateTime signTime;

    /** 报名时间 */
    private LocalDateTime createTime;

    public String getStatusText() {
        return SignupStatus.displayName(status);
    }

    /**
     * 当前学生是否可以取消这条报名（前端据此决定按钮是否可点）
     */
    public boolean isCancelable() {
        return SignupStatus.cancelable(status);
    }
}
