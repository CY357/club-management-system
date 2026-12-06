package com.club.signup.common;

/**
 * 社团状态常量（对应 club.status）
 * <p>
 * 流转：学生提交申请 -> 0 待审核 -> 管理员通过 1 已通过 / 驳回 2 已驳回
 */
public final class ClubStatus {

    /** 待审核 */
    public static final int PENDING = 0;

    /** 已通过 */
    public static final int APPROVED = 1;

    /** 已驳回 */
    public static final int REJECTED = 2;

    private ClubStatus() {
    }

    public static String displayName(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case PENDING:
                return "待审核";
            case APPROVED:
                return "已通过";
            case REJECTED:
                return "已驳回";
            default:
                return "未知";
        }
    }
}
