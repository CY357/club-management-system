package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 开启 / 修改活动签到参数（社长端）
 * <p>
 * 签到有效时间必须满足：开始时间 &lt; 截止时间。
 */
@Data
public class ActivityCheckinDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 签到开始时间 */
    @NotNull(message = "请选择签到开始时间")
    private LocalDateTime startTime;

    /** 签到截止时间 */
    @NotNull(message = "请选择签到截止时间")
    private LocalDateTime endTime;
}
