package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 学生注册请求参数
 * <p>
 * 仅开放学生自助注册；社团负责人账号由管理员在用户管理中开通。
 */
@Data
public class RegisterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 学号，同时作为登录账号 */
    @NotBlank(message = "请输入学号")
    @Pattern(regexp = "^[0-9A-Za-z]{6,20}$", message = "学号为 6-20 位数字或字母")
    private String username;

    /** 真实姓名 */
    @NotBlank(message = "请输入真实姓名")
    @Size(max = 20, message = "姓名不能超过 20 个字符")
    private String realName;

    /** 所在学院 */
    @NotBlank(message = "请输入所在学院")
    @Size(max = 100, message = "学院名称不能超过 100 个字符")
    private String college;

    /** 专业（选填） */
    @Size(max = 100, message = "专业名称不能超过 100 个字符")
    private String major;

    /** 手机号（选填） */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String phone;

    /** 登录密码（明文传输，服务端 BCrypt 加密存储） */
    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 32, message = "密码长度为 6-32 位")
    private String password;
}
