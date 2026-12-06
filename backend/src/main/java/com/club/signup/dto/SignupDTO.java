package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 学生报名参数
 */
@Data
public class SignupDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 活动ID */
    @NotNull(message = "请选择要报名的活动")
    private Long activityId;

    /** 报名备注（可选） */
    @Size(max = 255, message = "报名备注不能超过 255 个字符")
    private String remark;
}
