package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 活动签到统计出参（社长端）
 * <p>
 * 口径说明：
 * - shouldAttend（应到人数）= 已通过 + 已签到 的报名记录数（待审核、已取消、已驳回不算应到）
 * - checkedIn（实到人数）= 已签到记录数
 * - checkinRate（签到率）= 实到 / 应到，保留两位小数；应到为 0 时返回 0.00
 * <p>
 * notCheckedIn / checkinRate / checkinOpened 为派生属性，由 getter 计算，
 * 数据库只返回原始计数，避免统计口径在 SQL 与 Java 两处重复实现。
 */
@Data
public class CheckinStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long activityId;

    /** 活动标题 */
    private String activityTitle;

    /** 签到开始 / 截止时间，为空表示未开启签到 */
    private LocalDateTime checkinStartTime;

    private LocalDateTime checkinEndTime;

    /** 应到人数：已通过 + 已签到 */
    private Integer shouldAttend;

    /** 实到人数：已签到 */
    private Integer checkedIn;

    /** 待审核报名数（尚未确定是否应到，仅作参考） */
    private Integer pendingAudit;

    /**
     * 未签到人数 = 应到 - 实到
     */
    public Integer getNotCheckedIn() {
        int total = shouldAttend == null ? 0 : shouldAttend;
        int done = checkedIn == null ? 0 : checkedIn;
        return Math.max(0, total - done);
    }

    /**
     * 签到率（百分比，保留两位小数）
     */
    public BigDecimal getCheckinRate() {
        int total = shouldAttend == null ? 0 : shouldAttend;
        int done = checkedIn == null ? 0 : checkedIn;
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(done)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    /**
     * 是否已开启签到（设置了签到时间窗即视为开启）
     */
    public boolean isCheckinOpened() {
        return checkinStartTime != null && checkinEndTime != null;
    }
}
