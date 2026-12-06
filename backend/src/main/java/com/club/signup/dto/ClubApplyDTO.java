package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 学生提交社团创建申请参数
 */
@Data
public class ClubApplyDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 社团名称，全局唯一 */
    @NotBlank(message = "请输入社团名称")
    @Size(min = 2, max = 50, message = "社团名称长度为 2-50 个字符")
    private String name;

    /** 社团类别 */
    @NotBlank(message = "请选择社团类别")
    @Size(max = 50, message = "社团类别不能超过 50 个字符")
    private String category;

    /** 社团简介 */
    @NotBlank(message = "请填写社团简介")
    @Size(max = 1000, message = "社团简介不能超过 1000 个字符")
    private String intro;

    /** 社团 Logo 地址（选填） */
    @Size(max = 255, message = "Logo 地址过长")
    private String logo;
}
