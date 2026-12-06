package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 社团信息修改参数（社团负责人维护自己的社团）
 */
@Data
public class ClubUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入社团名称")
    @Size(min = 2, max = 50, message = "社团名称长度为 2-50 个字符")
    private String name;

    @NotBlank(message = "请选择社团类别")
    @Size(max = 50, message = "社团类别不能超过 50 个字符")
    private String category;

    @NotBlank(message = "请填写社团简介")
    @Size(max = 1000, message = "社团简介不能超过 1000 个字符")
    private String intro;

    @Size(max = 255, message = "Logo 地址过长")
    private String logo;
}
