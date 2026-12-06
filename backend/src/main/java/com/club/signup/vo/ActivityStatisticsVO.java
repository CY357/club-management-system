package com.club.signup.vo;

import com.club.signup.common.ActivityStatus;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 活动维度统计行
 * <p>
 * signupCount 为有效报名人数（含待审核），shouldAttend 为应到人数（已通过 + 已签到），
 * checkinCount 为已签到人数，participateRate = checkinCount / shouldAttend。
 */
@Data
public class ActivityStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long activityId;

    private String activityTitle;

    private Long clubId;

    private String clubName;

    /** 活动状态：2已发布 3进行中 4已结束 */
    private Integer status;

    /** 有效报名人数（含待审核） */
    private Long signupCount;

    /** 应到人数：已通过 + 已签到 */
    private Long shouldAttend;

    /** 签到人数 */
    private Long checkinCount;

    public String getStatusText() {
        return ActivityStatus.displayName(status);
    }

    /**
     * 实际参与率（百分比，保留两位小数）
     */
    public BigDecimal getParticipateRate() {
        long should = shouldAttend == null ? 0 : shouldAttend;
        long done = checkinCount == null ? 0 : checkinCount;
        if (should <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(done)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(should), 2, RoundingMode.HALF_UP);
    }
}
