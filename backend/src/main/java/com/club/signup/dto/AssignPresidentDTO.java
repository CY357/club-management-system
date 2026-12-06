package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 管理员为指定用户分配社团负责人身份时提交的参数
 */
@Data
public class AssignPresidentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 需要绑定的社团ID（必须是已通过审核的社团） */
    @NotNull(message = "请选择要绑定的社团")
    private Long clubId;
}
