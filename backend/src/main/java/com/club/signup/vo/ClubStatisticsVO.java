package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 社团维度统计行
 * <p>
 * 口径：activityCount 只统计对外可见的活动（已发布 / 进行中 / 已结束），
 * signupCount 为有效报名人次（不含已取消、已驳回），
 * participateRate = checkinCount / shouldAttend（应到 = 已通过 + 已签到），
 * 分母为 0 时返回 0.00，与签到模块的签到率口径完全一致。
 */
@Data
public class ClubStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long clubId;

    private String clubName;

    /** 活动数量 */
    private Long activityCount;

    /** 有效报名人次 */
    private Long signupCount;

    /** 应到人次：已通过 + 已签到 */
    private Long shouldAttend;

    /** 实到人次：已签到 */
    private Long checkinCount;

    /**
     * 参与率（百分比，保留两位小数）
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
