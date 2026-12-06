package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 修改个人资料请求参数
 * <p>
 * 仅允许修改「本人可维护」的字段：
 * 账号（username）、角色（role）、所属社团（clubId）、密码、状态
 * 一律不允许通过该接口修改，避免越权提权。
 */
@Data
public class UpdateProfileDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 真实姓名，为 null 表示不修改 */
    @Size(max = 20, message = "姓名不能超过 20 个字符")
    private String realName;

    /** 性别：0未知 1男 2女 */
    @Min(value = 0, message = "性别取值不合法")
    @Max(value = 2, message = "性别取值不合法")
    private Integer gender;

    /** 手机号，空串表示清空 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String phone;

    /** 邮箱，空串表示清空 */
    @Email(message = "请输入正确的邮箱地址")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    /** 学院 */
    @Size(max = 100, message = "学院名称不能超过 100 个字符")
    private String college;

    /** 专业 */
    @Size(max = 100, message = "专业名称不能超过 100 个字符")
    private String major;

    /** 班级 */
    @Size(max = 50, message = "班级名称不能超过 50 个字符")
    private String className;

    /** 头像地址 */
    @Size(max = 255, message = "头像地址过长")
    private String avatar;
}
