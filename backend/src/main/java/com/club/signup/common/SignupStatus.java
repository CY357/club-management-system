package com.club.signup.common;

/**
 * 报名状态常量（对应 activity_signup.status）
 * <p>
 * 流转：
 * <pre>
 *   0 待审核 --社长审核通过--> 1 已通过 --现场签到--> 3 已签到
 *      |--社长审核拒绝--> 4 已驳回（同时回补活动名额）
 *      |--学生在报名开始前取消--> 2 已取消
 *   1 已通过 --学生在活动开始前取消--> 2 已取消
 *   2 已取消 --重新报名（复用原记录）--> 0 / 1
 * </pre>
 * 只有「已取消」「已驳回」不占用名额，其余状态均占用名额。
 * <p>
 * 说明：4 已驳回是在原有 0~3 基础上追加的编码，不改动历史数据含义，
 * 用于承载社长审核拒绝的报名记录（拒绝与「学生主动取消」是两种不同业务语义，
 * 前者保留记录便于学生查看拒绝原因，后者由学生自己发起）。
 */
public final class SignupStatus {

    /** 待审核（活动 need_audit=1 时的初始状态） */
    public static final int PENDING = 0;

    /** 已通过（活动 need_audit=0 时报名即通过；或社长审核通过） */
    public static final int APPROVED = 1;

    /** 已取消（学生主动取消） */
    public static final int CANCELED = 2;

    /** 已签到 */
    public static final int CHECKED_IN = 3;

    /** 已驳回（社长审核拒绝） */
    public static final int REJECTED = 4;

    private SignupStatus() {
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
            case CANCELED:
                return "已取消";
            case CHECKED_IN:
                return "已签到";
            case REJECTED:
                return "已驳回";
            default:
                return "未知";
        }
    }

    /**
     * 是否为合法状态值（用于查询参数校验）
     */
    public static boolean isValid(Integer status) {
        return status != null && status >= PENDING && status <= REJECTED;
    }

    /**
     * 是否占用活动名额：待审核、已通过、已签到都占名额；已取消、已驳回不占
     */
    public static boolean occupiesSeat(Integer status) {
        return status != null && (status == PENDING || status == APPROVED || status == CHECKED_IN);
    }

    /**
     * 是否可以取消：只有待审核、已通过可取消；已签到说明已到场，不允许再取消
     */
    public static boolean cancelable(Integer status) {
        return status != null && (status == PENDING || status == APPROVED);
    }

    /**
     * 是否可以审核：只有待审核状态可以批量通过 / 拒绝
     */
    public static boolean auditable(Integer status) {
        return status != null && status == PENDING;
    }
}
