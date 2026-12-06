package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 报名批量审核参数（社长端）
 * <p>
 * 一次请求内「全部成功或全部回滚」：只要有一条记录不属于本社团、
 * 或状态已不是「待审核」，整批审核都会回滚，避免出现半成功的数据。
 */
@Data
public class SignupAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 待审核的报名记录ID集合（建议单次不超过 200 条） */
    @NotEmpty(message = "请选择要审核的报名记录")
    @Size(max = 200, message = "单次最多审核 200 条报名记录")
    private List<Long> signupIds;

    /** true 通过 / false 拒绝 */
    @NotNull(message = "请选择审核结果")
    private Boolean approved;

    /** 审核意见（拒绝时必填，通过时可选） */
    @Size(max = 255, message = "审核意见不能超过 255 个字符")
    private String auditRemark;
}
