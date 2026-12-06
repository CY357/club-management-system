package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 月度趋势点
 * <p>
 * month 格式 yyyy-MM，Service 会补齐区间内没有数据的月份（计数为 0），
 * 保证 ECharts x 轴月份连续。
 */
@Data
public class TrendPointVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 月份，yyyy-MM */
    private String month;

    /** 当月有效报名人次 */
    private Long signupCount;

    /** 当月签到人次 */
    private Long checkinCount;

    public TrendPointVO() {
    }

    public TrendPointVO(String month, Long signupCount, Long checkinCount) {
        this.month = month;
        this.signupCount = signupCount;
        this.checkinCount = checkinCount;
    }
}
