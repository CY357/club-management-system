package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 审核参数（社团审核 / 活动审核共用）
 */
@Data
public class AuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** true 通过，false 驳回 */
    @NotNull(message = "请选择审核结果")
    private Boolean approved;

    /** 驳回原因，驳回时必填 */
    @Size(max = 255, message = "驳回原因不能超过 255 个字符")
    private String reason;
}
