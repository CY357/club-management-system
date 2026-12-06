package com.club.signup.common;

import lombok.Getter;

/**
 * 统一业务状态码
 * <p>
 * 约定：
 * 200 成功 / 400 参数错误 / 401 未登录 / 403 无权限 / 500 系统异常
 * 1xxx 为业务码段，前端可根据 code 做精细化提示
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "请求参数不合法"),
    UNAUTHORIZED(401, "登录状态已失效，请重新登录"),
    FORBIDDEN(403, "没有访问该资源的权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方式不支持"),
    ERROR(500, "服务器开小差了，请稍后重试"),

    LOGIN_FAILED(1001, "用户名或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已被禁用，请联系管理员"),
    OLD_PASSWORD_ERROR(1003, "原密码不正确"),
    USER_NOT_FOUND(1004, "用户不存在"),
    USERNAME_EXISTS(1005, "账号已存在"),
    PASSWORD_NOT_MATCH(1006, "两次输入的密码不一致"),
    OPERATION_FORBIDDEN(1007, "不允许对该账号执行此操作"),
    USER_STATUS_INVALID(1008, "账号状态不合法"),
    NOT_PRESIDENT(1009, "该用户不是社团负责人"),

    CLUB_NOT_FOUND(2001, "社团不存在"),
    CLUB_NOT_APPROVED(2002, "社团尚未通过审核"),
    CLUB_PRESIDENT_EXISTS(2003, "该社团已绑定其他负责人，请先解除原负责人绑定"),
    CLUB_NAME_EXISTS(2004, "社团名称已存在"),
    CLUB_APPLY_EXISTS(2005, "您已有待审核或已通过的社团，请勿重复申请"),
    CLUB_STATUS_INVALID(2006, "当前社团状态不支持该操作"),

    ACTIVITY_NOT_FOUND(3001, "活动不存在"),
    ACTIVITY_OFFLINE(3002, "活动已下线"),
    ACTIVITY_NOT_START(3003, "活动尚未开始报名"),
    ACTIVITY_SIGNUP_CLOSED(3004, "报名已截止"),
    SIGNUP_FULL(3005, "报名名额已满"),
    SIGNUP_DUPLICATED(3006, "您已报名该活动，请勿重复报名"),
    SIGNUP_NOT_FOUND(3007, "报名记录不存在"),
    SIGNUP_CANNOT_CANCEL(3008, "当前状态不支持取消报名"),
    ACTIVITY_STATUS_INVALID(3009, "当前活动状态不支持该操作"),
    ACTIVITY_TIME_INVALID(3010, "时间设置不合法"),
    ACTIVITY_NOT_OWNER(3011, "只能管理本社团的活动"),
    SIGNUP_STATUS_INVALID(3012, "当前报名状态不支持该操作"),
    CHECKIN_NOT_OPENED(3013, "该活动尚未开启签到"),
    CHECKIN_NOT_START(3014, "签到尚未开始"),
    CHECKIN_CLOSED(3015, "签到已结束"),
    CHECKIN_DUPLICATED(3016, "您已签到，请勿重复签到"),
    CHECKIN_NOT_ALLOWED(3017, "当前报名状态不支持签到"),

    SYSTEM_MAINTENANCE(1010, "系统维护中，暂只允许管理员登录"),
    REGISTER_CLOSED(1011, "学生自主注册功能已关闭，请联系管理员");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
