package com.club.signup.common;

/**
 * 角色常量定义（与数据库 sys_user.role 字段保持一致）
 */
public final class RoleConstants {

    /** 学生 */
    public static final String STUDENT = "STUDENT";

    /** 社团负责人（社长） */
    public static final String PRESIDENT = "PRESIDENT";

    /** 系统管理员 */
    public static final String ADMIN = "ADMIN";

    private RoleConstants() {
    }

    /**
     * 角色中文名称
     */
    public static String displayName(String role) {
        if (role == null) {
            return "未知角色";
        }
        switch (role) {
            case STUDENT:
                return "学生";
            case PRESIDENT:
                return "社团负责人";
            case ADMIN:
                return "系统管理员";
            default:
                return "未知角色";
        }
    }
}
