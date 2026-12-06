package com.club.signup.vo;

import com.club.signup.common.SignupStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生签到结果出参
 * <p>
 * 签到成功后直接把「签到时间 + 签到状态」回给前端，
 * 避免前端为了刷新状态再发一次「我的报名」详情请求。
 * <p>
 * statusText 为派生属性，与报名记录中的 status 展示文案保持同一套定义。
 */
@Data
public class CheckinResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 活动ID */
    private Long activityId;

    /** 活动标题，便于前端直接提示「已签到：xxx活动」 */
    private String activityTitle;

    /** 签到人ID */
    private Long userId;

    /** 签到后的报名状态：固定为 3 已签到 */
    private Integer status;

    /** 签到时间（数据库写入值，精度到秒） */
    private LocalDateTime signTime;

    public String getStatusText() {
        return SignupStatus.displayName(status);
    }
}
