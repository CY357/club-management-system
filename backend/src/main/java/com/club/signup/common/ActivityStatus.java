package com.club.signup.common;

/**
 * 活动状态常量（对应 club_activity.status）
 * <p>
 * 完整流转：
 * <pre>
 *   0 草稿 --提交审核--> 1 待审核 --管理员审核通过--> 2 已发布(报名中) --活动开始时间到--> 3 进行中 --活动结束时间到--> 4 已结束
 *                          |--管理员驳回--> 6 已驳回 --社长修改后重新提交--> 1 待审核
 *   2 已发布 / 3 进行中 --社长下架--> 5 已下架 --重新提交审核--> 1 待审核
 * </pre>
 * 其中 2 -> 3 -> 4 由 ActivityStatusScheduler 定时刷新，无需人工干预。
 */
public final class ActivityStatus {

    /** 草稿（仅社长可见） */
    public static final int DRAFT = 0;

    /** 待审核（管理员可见） */
    public static final int PENDING_AUDIT = 1;

    /** 已发布（报名中，学生可见） */
    public static final int PUBLISHED = 2;

    /** 进行中（活动已开始，学生可见） */
    public static final int ONGOING = 3;

    /** 已结束（学生可见，只读） */
    public static final int FINISHED = 4;

    /** 已下架（社长主动下架，学生不可见） */
    public static final int OFFLINE = 5;

    /** 已驳回（管理员审核不通过，学生不可见） */
    public static final int REJECTED = 6;

    private ActivityStatus() {
    }

    public static String displayName(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case DRAFT:
                return "草稿";
            case PENDING_AUDIT:
                return "待审核";
            case PUBLISHED:
                return "报名中";
            case ONGOING:
                return "进行中";
            case FINISHED:
                return "已结束";
            case OFFLINE:
                return "已下架";
            case REJECTED:
                return "已驳回";
            default:
                return "未知";
        }
    }

    /**
     * 学生端是否可见（已审核通过并对外展示的状态）
     */
    public static boolean visibleToStudent(Integer status) {
        return status != null
                && (status == PUBLISHED || status == ONGOING || status == FINISHED);
    }

    /**
     * 是否可以编辑（已发布之后需先下架再修改，保证学生看到的信息稳定）
     */
    public static boolean editable(Integer status) {
        return status != null
                && (status == DRAFT || status == REJECTED || status == OFFLINE);
    }

    /**
     * 是否可以提交审核
     */
    public static boolean submittable(Integer status) {
        return status != null
                && (status == DRAFT || status == REJECTED || status == OFFLINE);
    }

    /**
     * 是否可以下架
     */
    public static boolean offlineable(Integer status) {
        return status != null && (status == PUBLISHED || status == ONGOING);
    }
}
