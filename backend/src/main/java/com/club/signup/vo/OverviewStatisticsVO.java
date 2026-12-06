package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 统计总览（管理员看全校，社长看本社团）
 * <p>
 * participateRate = checkinCount / shouldAttend，口径与签到率一致。
 */
@Data
public class OverviewStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 已通过审核的社团数 */
    private Long clubCount;

    /** 活动数（已发布 / 进行中 / 已结束） */
    private Long activityCount;

    /** 有效报名人次 */
    private Long signupCount;

    /** 应到人次：已通过 + 已签到 */
    private Long shouldAttend;

    /** 实到人次：已签到 */
    private Long checkinCount;

    /**
     * 整体参与率（百分比，保留两位小数）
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
