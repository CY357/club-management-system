package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.ActivityStatus;
import com.club.signup.common.BusinessException;
import com.club.signup.common.ClubStatus;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.dto.ActivitySaveDTO;
import com.club.signup.dto.AuditDTO;
import com.club.signup.entity.Club;
import com.club.signup.entity.ClubActivity;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ClubActivityMapper;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.ActivityService;
import com.club.signup.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 活动业务实现
 * <p>
 * 状态流转规则见 {@link ActivityStatus}，其中 2 -> 3 -> 4 由定时任务按时间自动推进；
 * 0 -> 1、1 -> 2/6、2/3 -> 5 由人工动作触发。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ClubActivityMapper clubActivityMapper;
    private final ClubMapper clubMapper;

    // ==================== 学生端 ====================

    @Override
    public PageResult<ActivityVO> pageStudentActivities(ActivityQueryDTO query) {
        // 先按时间推一次状态，保证学生看到的状态是最新的
        refreshTimeBasedStatus();

        if (query.getStatus() == null) {
            // 需求：学生端默认只看「报名中」
            query.setStatus(ActivityStatus.PUBLISHED);
        } else if (!ActivityStatus.visibleToStudent(query.getStatus())) {
            // 变成 OR 越权：草稿、待审核、已驳回、已下架一律不可查
            throw new BusinessException(ResultCode.PARAM_ERROR, "活动状态筛选不合法");
        }
        Page<ActivityVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<ActivityVO> result = clubActivityMapper.selectActivityPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public ActivityVO getStudentActivityDetail(Long activityId) {
        refreshTimeBasedStatus();
        ActivityVO activity = clubActivityMapper.selectActivityDetail(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (!ActivityStatus.visibleToStudent(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_OFFLINE, "该活动暂未发布或已下架");
        }
        return activity;
    }

    // ==================== 社长端 ====================

    @Override
    public PageResult<ActivityVO> pageMyActivities(ActivityQueryDTO query) {
        Club club = requireMyApprovedClub();
        query.setClubId(club.getId());
        Page<ActivityVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<ActivityVO> result = clubActivityMapper.selectActivityPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public ActivityVO getMyActivityDetail(Long activityId) {
        Club club = requireMyApprovedClub();
        ActivityVO activity = clubActivityMapper.selectActivityDetail(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (!club.getId().equals(activity.getClubId())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_OWNER);
        }
        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createActivity(ActivitySaveDTO dto) {
        Club club = requireMyApprovedClub();
        validateTime(dto);

        boolean submit = Boolean.TRUE.equals(dto.getSubmit());
        if (submit) {
            requireSignupNotExpired(dto.getSignupEndTime());
        }

        ClubActivity activity = new ClubActivity();
        activity.setClubId(club.getId());
        fillActivity(activity, dto);
        activity.setCurrentParticipants(0);
        activity.setStatus(submit ? ActivityStatus.PENDING_AUDIT : ActivityStatus.DRAFT);
        activity.setRejectReason(null);
        activity.setCreatorId(SecurityUtils.getUserId());
        activity.setDeleted(0);
        clubActivityMapper.insert(activity);

        log.info("[活动] 社长 {} {}活动「{}」(id={})",
                SecurityUtils.getUser().getUsername(), submit ? "提交审核" : "保存草稿", activity.getTitle(), activity.getId());
        return activity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivity(Long activityId, ActivitySaveDTO dto) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());
        if (!ActivityStatus.editable(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "已发布的活动请先下架再编辑");
        }
        validateTime(dto);
        int current = activity.getCurrentParticipants() == null ? 0 : activity.getCurrentParticipants();
        if (dto.getMaxParticipants() > 0 && dto.getMaxParticipants() < current) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "报名人数上限不能小于当前已报名人数（" + current + "）");
        }

        ClubActivity update = new ClubActivity();
        update.setId(activity.getId());
        fillActivity(update, dto);
        clubActivityMapper.updateById(update);

        log.info("[活动] 社长 {} 编辑活动「{}」(id={})",
                SecurityUtils.getUser().getUsername(), update.getTitle(), activityId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(Long activityId) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());
        if (!ActivityStatus.submittable(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "当前状态不支持提交审核");
        }
        requireSignupNotExpired(activity.getSignupEndTime());

        clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                .eq(ClubActivity::getId, activityId)
                .set(ClubActivity::getStatus, ActivityStatus.PENDING_AUDIT)
                .set(ClubActivity::getRejectReason, null));

        log.info("[活动] 社长 {} 提交活动「{}」审核",
                SecurityUtils.getUser().getUsername(), activity.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineActivity(Long activityId) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());
        if (!ActivityStatus.offlineable(activity.getStatus())) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "只有已发布或进行中的活动才能下架");
        }

        clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                .eq(ClubActivity::getId, activityId)
                .set(ClubActivity::getStatus, ActivityStatus.OFFLINE));

        log.info("[活动] 社长 {} 下架活动「{}」",
                SecurityUtils.getUser().getUsername(), activity.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteActivity(Long activityId) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());
        if (activity.getStatus() != ActivityStatus.DRAFT && activity.getStatus() != ActivityStatus.REJECTED) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "仅草稿或已驳回的活动可以删除");
        }
        clubActivityMapper.deleteById(activityId);
        log.info("[活动] 社长 {} 删除活动「{}」",
                SecurityUtils.getUser().getUsername(), activity.getTitle());
    }

    // ==================== 管理员端 ====================

    @Override
    public PageResult<ActivityVO> pageAdminActivities(ActivityQueryDTO query) {
        refreshTimeBasedStatus();
        Page<ActivityVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<ActivityVO> result = clubActivityMapper.selectActivityPage(page, query);
        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditActivity(Long activityId, AuditDTO dto) {
        ClubActivity activity = clubActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (activity.getStatus() == null || activity.getStatus() != ActivityStatus.PENDING_AUDIT) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "只有待审核的活动可以审核");
        }

        if (Boolean.TRUE.equals(dto.getApproved())) {
            if (activity.getSignupEndTime() != null && activity.getSignupEndTime().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ResultCode.ACTIVITY_TIME_INVALID, "报名截止时间已过，不能通过审核");
            }
            clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                    .eq(ClubActivity::getId, activityId)
                    .set(ClubActivity::getStatus, ActivityStatus.PUBLISHED)
                    .set(ClubActivity::getRejectReason, null));
            log.info("[活动] 管理员 {} 审核通过活动「{}」",
                    SecurityUtils.getUser().getUsername(), activity.getTitle());
        } else {
            if (!StringUtils.hasText(dto.getReason())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "请填写驳回原因");
            }
            clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                    .eq(ClubActivity::getId, activityId)
                    .set(ClubActivity::getStatus, ActivityStatus.REJECTED)
                    .set(ClubActivity::getRejectReason, dto.getReason().trim()));
            log.info("[活动] 管理员 {} 驳回活动「{}」：{}",
                    SecurityUtils.getUser().getUsername(), activity.getTitle(), dto.getReason());
        }
    }

    // ==================== 状态自动流转 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshTimeBasedStatus() {
        int ongoing = clubActivityMapper.moveToOngoing();
        int finished = clubActivityMapper.moveToFinished();
        if (ongoing > 0 || finished > 0) {
            log.info("[活动状态] 自动流转：进入进行中 {} 个，进入已结束 {} 个", ongoing, finished);
        }
        return ongoing + finished;
    }

    // ==================== 内部方法 ====================

    /**
     * 当前登录人必须是「已绑定、且社团已通过审核」的社长
     */
    private Club requireMyApprovedClub() {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.PRESIDENT.equals(user.getRole()) || user.getClubId() == null) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "您尚未绑定社团，无法管理活动");
        }
        Club club = clubMapper.selectById(user.getClubId());
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != ClubStatus.APPROVED) {
            throw new BusinessException(ResultCode.CLUB_NOT_APPROVED);
        }
        return club;
    }

    /**
     * 活动必须存在且属于当前社长的社团
     */
    private ClubActivity requireOwnedActivity(Long activityId, Long clubId) {
        ClubActivity activity = clubActivityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        if (!clubId.equals(activity.getClubId())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_OWNER);
        }
        return activity;
    }

    private void fillActivity(ClubActivity activity, ActivitySaveDTO dto) {
        activity.setTitle(dto.getTitle().trim());
        activity.setCover(StringUtils.hasText(dto.getCover()) ? dto.getCover().trim() : null);
        activity.setContent(dto.getContent().trim());
        activity.setLocation(dto.getLocation().trim());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setSignupStartTime(dto.getSignupStartTime());
        activity.setSignupEndTime(dto.getSignupEndTime());
        activity.setMaxParticipants(dto.getMaxParticipants());
        activity.setNeedAudit(dto.getNeedAudit() == null ? 0 : dto.getNeedAudit());
    }

    /**
     * 时间合法性校验：报名开始 < 报名截止 &lt;= 活动开始 &lt; 活动结束
     */
    private void validateTime(ActivitySaveDTO dto) {
        if (!dto.getSignupStartTime().isBefore(dto.getSignupEndTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_TIME_INVALID, "报名开始时间必须早于报名截止时间");
        }
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_TIME_INVALID, "活动开始时间必须早于活动结束时间");
        }
        if (dto.getSignupEndTime().isAfter(dto.getStartTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_TIME_INVALID, "报名截止时间不能晚于活动开始时间");
        }
    }

    private void requireSignupNotExpired(LocalDateTime signupEndTime) {
        if (signupEndTime != null && signupEndTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.ACTIVITY_SIGNUP_CLOSED, "报名截止时间已过，请先调整时间");
        }
    }
}
