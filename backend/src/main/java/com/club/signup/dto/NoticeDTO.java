package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 公告新增 / 编辑入参
 */
@Data
public class NoticeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "公告标题不能超过 100 个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 2000, message = "公告内容不能超过 2000 个字符")
    private String content;

    /** 可见范围：ALL 全部 / STUDENT 学生 / PRESIDENT 社长 */
    @Pattern(regexp = "ALL|STUDENT|PRESIDENT", message = "可见范围不合法")
    private String targetRole = "ALL";

    /** 状态：1 发布 0 下线 */
    private Integer status = 1;
}
