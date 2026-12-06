package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 学生提交签到参数
 */
@Data
public class CheckinDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 签到活动ID */
    @NotNull(message = "请选择要签到的活动")
    private Long activityId;
}
