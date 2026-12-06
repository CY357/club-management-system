package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.ActivityStatus;
import com.club.signup.common.BusinessException;
import com.club.signup.common.ClubStatus;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.common.SignupStatus;
import com.club.signup.dto.ActivityCheckinDTO;
import com.club.signup.dto.CheckinDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.entity.ActivitySignup;
import com.club.signup.entity.Club;
import com.club.signup.entity.ClubActivity;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ActivitySignupMapper;
import com.club.signup.mapper.ClubActivityMapper;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.CheckinService;
import com.club.signup.vo.CheckinResultVO;
import com.club.signup.vo.CheckinStatsVO;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 活动签到业务实现
 * <p>
 * 并发与一致性要点：
 * <ol>
 *   <li>签到用条件 UPDATE（WHERE status = 1）把「判断 + 修改」合并成一条 SQL，
 *       并发重复签到只有一次能成功，其余返回「请勿重复签到」；</li>
 *   <li>签到不改变 current_participants：已通过报名本来就占用名额，
 *       签到只是把报名记录从「已通过」推进到「已签到」，名额口径不变；</li>
 *   <li>签到窗口以活动表上的 checkin_start_time / checkin_end_time 为准，
 *       由社长显式开启，未开启或超出时间窗一律拒绝。</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final ClubActivityMapper clubActivityMapper;
    private final ActivitySignupMapper activitySignupMapper;
    private final ClubMapper clubMapper;

    // ==================== 社长端：签到设置 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void openCheckin(Long activityId, ActivityCheckinDTO dto) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());

        // 草稿 / 待审核 / 已下架 / 已驳回的活动还没有公开报名，开启签到没有意义
        Integer status = activity.getStatus();
        if (status == null
                || (status != ActivityStatus.PUBLISHED && status != ActivityStatus.ONGOING)) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "只有报名中或进行中的活动可以开启签到");
        }
        if (!dto.getStartTime().isBefore(dto.getEndTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_TIME_INVALID, "签到开始时间必须早于签到截止时间");
        }

        clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                .eq(ClubActivity::getId, activityId)
                .set(ClubActivity::getCheckinStartTime, dto.getStartTime())
                .set(ClubActivity::getCheckinEndTime, dto.getEndTime()));

        log.info("[签到] 社长 {} 开启活动「{}」签到：{} ~ {}",
                SecurityUtils.getUser().getUsername(), activity.getTitle(),
                dto.getStartTime(), dto.getEndTime());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeCheckin(Long activityId) {
        Club club = requireMyApprovedClub();
        ClubActivity activity = requireOwnedActivity(activityId, club.getId());

        clubActivityMapper.update(null, new LambdaUpdateWrapper<ClubActivity>()
                .eq(ClubActivity::getId, activityId)
                .set(ClubActivity::getCheckinStartTime, null)
                .set(ClubActivity::getCheckinEndTime, null));

        log.info("[签到] 社长 {} 关闭活动「{}」签到",
                SecurityUtils.getUser().getUsername(), activity.getTitle());
    }

    // ==================== 学生端：提交签到 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinResultVO checkin(CheckinDTO dto) {
        SysUser user = SecurityUtils.getUser();

        ClubActivity activity = clubActivityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }

        // ---------- 1. 签到时间窗校验 ----------
        if (activity.getCheckinStartTime() == null || activity.getCheckinEndTime() == null) {
            throw new BusinessException(ResultCode.CHECKIN_NOT_OPENED);
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getCheckinStartTime())) {
            throw new BusinessException(ResultCode.CHECKIN_NOT_START);
        }
        if (now.isAfter(activity.getCheckinEndTime())) {
            throw new BusinessException(ResultCode.CHECKIN_CLOSED);
        }

        // 已结束 / 已下架等活动不允许签到
        Integer activityStatus = activity.getStatus();
        if (activityStatus == null
                || (activityStatus != ActivityStatus.PUBLISHED && activityStatus != ActivityStatus.ONGOING)) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "活动当前状态不可签到");
        }

        // ---------- 2. 报名状态校验 ----------
        ActivitySignup signup = findSignup(activity.getId(), user.getId());
        if (signup == null) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND, "请先报名该活动");
        }
        if (signup.getStatus() != null && signup.getStatus() == SignupStatus.CHECKED_IN) {
            throw new BusinessException(ResultCode.CHECKIN_DUPLICATED);
        }
        if (signup.getStatus() == null || signup.getStatus() != SignupStatus.APPROVED) {
            throw new BusinessException(ResultCode.CHECKIN_NOT_ALLOWED, "报名尚未通过审核，暂不能签到");
        }

        // ---------- 3. 条件更新，保证同一用户同一活动只成功签到一次 ----------
        // SQL：UPDATE activity_signup SET status = 3, sign_time = ?
        //      WHERE activity_id = ? AND user_id = ? AND status = 1
        // 并发关键点：两个请求同时签到，InnoDB 行锁使第二个事务看到的 status 已变为 3，
        // 条件不成立 -> 受影响行数 0 -> 返回「请勿重复签到」，不会产生重复签到时间。
        int rows = activitySignupMapper.checkin(activity.getId(), user.getId(), now);
        if (rows == 0) {
            // 兜底：重新读取一次，区分「已签到」和「报名状态已变更（如刚被取消）」
            ActivitySignup latest = findSignup(activity.getId(), user.getId());
            if (latest != null && latest.getStatus() != null && latest.getStatus() == SignupStatus.CHECKED_IN) {
                throw new BusinessException(ResultCode.CHECKIN_DUPLICATED);
            }
            throw new BusinessException(ResultCode.CHECKIN_NOT_ALLOWED);
        }

        log.info("[签到] 用户 {} 签到活动「{}」(id={}) 成功",
                user.getUsername(), activity.getTitle(), activity.getId());

        // 回查一次拿到数据库落库后的签到时间（DATETIME 精度到秒，避免返回内存里的纳秒值）
        ActivitySignup signed = findSignup(activity.getId(), user.getId());
        CheckinResultVO result = new CheckinResultVO();
        result.setActivityId(activity.getId());
        result.setActivityTitle(activity.getTitle());
        result.setUserId(user.getId());
        result.setStatus(SignupStatus.CHECKED_IN);
        result.setSignTime(signed == null ? now : signed.getSignTime());
        return result;
    }

    // ==================== 社长端：签到名单与统计 ====================

    @Override
    public PageResult<SignupVO> pageActivityCheckins(SignupQueryDTO query) {
        Club club = requireMyApprovedClub();
        if (query.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先选择要查看的活动");
        }
        ClubActivity activity = requireOwnedActivity(query.getActivityId(), club.getId());

        // 签到名单只有两种状态：已通过(1) 未签到、已签到(3)
        Integer status = query.getStatus();
        if (status != null && status != SignupStatus.APPROVED && status != SignupStatus.CHECKED_IN) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "签到名单仅支持按「已通过 / 已签到」筛选");
        }

        query.setClubId(club.getId());
        query.setUserId(null);
        Page<SignupVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<SignupVO> result = activitySignupMapper.selectCheckinPage(page, query);
        log.debug("[签到] 社长 {} 查看活动「{}」签到名单", SecurityUtils.getUser().getUsername(), activity.getTitle());
        return PageResult.of(result);
    }

    @Override
    public CheckinStatsVO getCheckinStats(Long activityId) {
        Club club = requireMyApprovedClub();
        requireOwnedActivity(activityId, club.getId());

        CheckinStatsVO stats = activitySignupMapper.selectCheckinStats(activityId);
        if (stats == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        return stats;
    }

    // ==================== 内部方法 ====================

    private ActivitySignup findSignup(Long activityId, Long userId) {
        return activitySignupMapper.selectOne(new LambdaQueryWrapper<ActivitySignup>()
                .eq(ActivitySignup::getActivityId, activityId)
                .eq(ActivitySignup::getUserId, userId));
    }

    /**
     * 当前登录人必须是「已绑定、且社团已通过审核」的社长
     */
    private Club requireMyApprovedClub() {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.PRESIDENT.equals(user.getRole()) || user.getClubId() == null) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "您尚未绑定社团，无法管理签到");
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
}
