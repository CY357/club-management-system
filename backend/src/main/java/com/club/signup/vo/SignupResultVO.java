package com.club.signup.vo;

import com.club.signup.common.SignupStatus;
import lombok.Data;

import java.io.Serializable;

/**
 * 报名结果出参
 * <p>
 * 前端据此区分提示文案：
 * - 待审核：需要社长审核，提示「已提交，等待审核」
 * - 已通过：活动无需审核，提示「报名成功」
 */
@Data
public class SignupResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 报名记录ID */
    private Long id;

    private Long activityId;

    /** 0待审核 1已通过 */
    private Integer status;

    public static SignupResultVO of(Long id, Long activityId, Integer status) {
        SignupResultVO vo = new SignupResultVO();
        vo.setId(id);
        vo.setActivityId(activityId);
        vo.setStatus(status);
        return vo;
    }

    public String getStatusText() {
        return SignupStatus.displayName(status);
    }
}
