package com.club.signup.vo;

import com.club.signup.common.ActivityStatus;
import com.club.signup.entity.ClubActivity;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动出参（列表 / 详情共用）
 * <p>
 * statusText / signupable / remaining 为计算属性：
 * - signupable：当前是否处于可报名状态（已发布 + 在报名时间窗内 + 未满员）
 * - remaining：剩余名额，maxParticipants=0（不限）时返回 null
 */
@Data
public class ActivityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long clubId;

    /** 社团名称（关联 club.name） */
    private String clubName;

    private String title;

    private String cover;

    private String content;

    private String location;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private LocalDateTime signupStartTime;

    private LocalDateTime signupEndTime;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private Integer needAudit;

    /** 签到开始时间（为空表示未开启签到） */
    private LocalDateTime checkinStartTime;

    /** 签到截止时间 */
    private LocalDateTime checkinEndTime;

    /** 0草稿 1待审核 2已发布 3进行中 4已结束 5已下架 6已驳回 */
    private Integer status;

    private String rejectReason;

    private Long creatorId;

    private LocalDateTime createTime;

    public String getStatusText() {
        return ActivityStatus.displayName(status);
    }

    /**
     * 报名阶段文案：报名未开始 / 报名中 / 报名已截止 / 名额已满 / 已结束 / 未开放
     */
    public String getSignupPhase() {
        if (status == null) {
            return "未知";
        }
        if (status == ActivityStatus.DRAFT || status == ActivityStatus.PENDING_AUDIT
                || status == ActivityStatus.OFFLINE || status == ActivityStatus.REJECTED) {
            return "未开放";
        }
        if (status == ActivityStatus.FINISHED) {
            return "已结束";
        }
        LocalDateTime now = LocalDateTime.now();
        if (signupStartTime != null && now.isBefore(signupStartTime)) {
            return "报名未开始";
        }
        if (signupEndTime != null && now.isAfter(signupEndTime)) {
            return "报名已截止";
        }
        if (isFull()) {
            return "名额已满";
        }
        if (status == ActivityStatus.ONGOING) {
            return "活动进行中";
        }
        return "报名中";
    }

    public boolean isSignupable() {
        if (status == null || status != ActivityStatus.PUBLISHED) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (signupStartTime != null && now.isBefore(signupStartTime)) {
            return false;
        }
        if (signupEndTime != null && now.isAfter(signupEndTime)) {
            return false;
        }
        return !isFull();
    }

    public Integer getRemaining() {
        if (maxParticipants == null || maxParticipants <= 0) {
            return null;
        }
        int current = currentParticipants == null ? 0 : currentParticipants;
        return Math.max(0, maxParticipants - current);
    }

    private boolean isFull() {
        if (maxParticipants == null || maxParticipants <= 0) {
            return false;
        }
        int current = currentParticipants == null ? 0 : currentParticipants;
        return current >= maxParticipants;
    }

    public static ActivityVO of(ClubActivity activity, String clubName) {
        ActivityVO vo = new ActivityVO();
        vo.setId(activity.getId());
        vo.setClubId(activity.getClubId());
        vo.setClubName(clubName);
        vo.setTitle(activity.getTitle());
        vo.setCover(activity.getCover());
        vo.setContent(activity.getContent());
        vo.setLocation(activity.getLocation());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setSignupStartTime(activity.getSignupStartTime());
        vo.setSignupEndTime(activity.getSignupEndTime());
        vo.setMaxParticipants(activity.getMaxParticipants());
        vo.setCurrentParticipants(activity.getCurrentParticipants());
        vo.setNeedAudit(activity.getNeedAudit());
        vo.setStatus(activity.getStatus());
        vo.setRejectReason(activity.getRejectReason());
        vo.setCreatorId(activity.getCreatorId());
        vo.setCreateTime(activity.getCreateTime());
        return vo;
    }
}
