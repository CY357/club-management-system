package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.ActivityStatus;
import com.club.signup.common.BusinessException;
import com.club.signup.common.ClubStatus;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.common.SignupStatus;
import com.club.signup.dto.SignupAuditDTO;
import com.club.signup.dto.SignupDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.entity.ActivitySignup;
import com.club.signup.entity.Club;
import com.club.signup.entity.ClubActivity;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ActivitySignupMapper;
import com.club.signup.mapper.ClubActivityMapper;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.SignupService;
import com.club.signup.vo.SignupResultVO;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * 活动报名业务实现
 * <p>
 * 一致性设计（重点）：
 * <ol>
 *   <li><b>事务</b>：报名 = 名额 +1 且新增报名记录，两件事在同一个事务里，
 *       任何一步失败整体回滚，不会出现「扣了名额却没记录」或「有记录却没扣名额」。</li>
 *   <li><b>防超报</b>：名额自增使用条件 UPDATE（current_participants &lt; max_participants），
 *       把「判断 + 修改」合并成一条 SQL，由 InnoDB 行锁串行化并发请求。</li>
 *   <li><b>防重复报名</b>：应用层先查一次历史记录做友好提示，
 *       数据库唯一索引 uk_signup_activity_user 作为并发兜底，插入冲突即回滚。</li>
 *   <li><b>锁顺序</b>：报名与取消都遵循「先锁活动行、再锁报名行」的顺序，避免交叉等待死锁。</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignupServiceImpl implements SignupService {

    private final ActivitySignupMapper activitySignupMapper;
    private final ClubActivityMapper clubActivityMapper;
    private final ClubMapper clubMapper;

    /** 单次导出的最大行数，防止一次性导出过多数据打爆内存 / 带宽 */
    @Value("${app.export.excel.max-rows:5000}")
    private int maxExportRows = 5000;

    // ==================== 报名 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SignupResultVO signup(SignupDTO dto) {
        SysUser user = SecurityUtils.getUser();

        ClubActivity activity = clubActivityMapper.selectById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }

        // ---------- 1. 校验报名时间是否有效 ----------
        LocalDateTime now = LocalDateTime.now();
        if (activity.getSignupStartTime() != null && now.isBefore(activity.getSignupStartTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_START);
        }
        if (activity.getSignupEndTime() != null && now.isAfter(activity.getSignupEndTime())) {
            throw new BusinessException(ResultCode.ACTIVITY_SIGNUP_CLOSED);
        }

        // 活动必须是「已发布（报名中）」：草稿 / 待审核 / 已下架 / 已驳回 / 已结束都不允许报名
        if (activity.getStatus() == null || activity.getStatus() != ActivityStatus.PUBLISHED) {
            throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "活动当前状态不可报名");
        }

        // ---------- 2. 校验名额是否充足（预检查，仅用于给出友好提示） ----------
        // 真正的名额判定在步骤 4 的条件 UPDATE 中完成，这里读到的值可能已被并发请求改动，
        // 因此不能把这里的判断当作最终结论。
        int max = activity.getMaxParticipants() == null ? 0 : activity.getMaxParticipants();
        int current = activity.getCurrentParticipants() == null ? 0 : activity.getCurrentParticipants();
        if (max > 0 && current >= max) {
            throw new BusinessException(ResultCode.SIGNUP_FULL);
        }

        // ---------- 3. 校验是否已报名（预检查 + 后续唯一索引兜底） ----------
        ActivitySignup exist = activitySignupMapper.selectOne(new LambdaQueryWrapper<ActivitySignup>()
                .eq(ActivitySignup::getActivityId, activity.getId())
                .eq(ActivitySignup::getUserId, user.getId()));
        // 只有「已取消」的记录允许重新报名，其余状态一律视为重复报名
        if (exist != null && exist.getStatus() != null && exist.getStatus() != SignupStatus.CANCELED) {
            throw new BusinessException(ResultCode.SIGNUP_DUPLICATED);
        }

        int initStatus = activity.getNeedAudit() != null && activity.getNeedAudit() == 1
                ? SignupStatus.PENDING : SignupStatus.APPROVED;
        String remark = StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim() : null;

        // ---------- 4. 原子扣减名额 ----------
        // SQL：UPDATE club_activity SET current_participants = current_participants + 1
        //      WHERE id = ? AND deleted = 0 AND status = 2
        //        AND (max_participants = 0 OR current_participants < max_participants)
        // 并发关键点：多个用户同时抢最后一个名额时，该行会被 InnoDB 排他锁串行化，
        // 只有第一个事务能把 current_participants 从 max-1 改成 max，其余事务因
        // WHERE 条件不成立而受影响行数为 0 —— 不会出现超报。
        int occupied = clubActivityMapper.increaseParticipants(activity.getId());
        if (occupied == 0) {
            // 受影响行数为 0 只有两种可能：名额被抢完，或活动状态刚被改成非「报名中」
            ClubActivity latest = clubActivityMapper.selectById(activity.getId());
            if (latest == null || latest.getStatus() == null || latest.getStatus() != ActivityStatus.PUBLISHED) {
                throw new BusinessException(ResultCode.ACTIVITY_STATUS_INVALID, "活动状态已变更，无法报名");
            }
            throw new BusinessException(ResultCode.SIGNUP_FULL);
        }

        // ---------- 5. 写入报名记录 ----------
        if (exist == null) {
            ActivitySignup record = new ActivitySignup();
            record.setActivityId(activity.getId());
            record.setUserId(user.getId());
            record.setStatus(initStatus);
            record.setApplyRemark(remark);
            try {
                activitySignupMapper.insert(record);
            } catch (DuplicateKeyException e) {
                // 并发兜底：两个请求同时通过步骤 3 的检查时，唯一索引 uk_signup_activity_user
                // 只允许一个插入成功，另一个在此抛出 1062 重复键：
                //   - 向上抛业务异常 -> 当前事务整体回滚
                //   - 步骤 4 已经 +1 的 current_participants 随回滚自动还原，不会造成名额泄漏
                log.warn("[报名] 唯一索引拦截重复报名：activityId={}, userId={}", activity.getId(), user.getId());
                throw new BusinessException(ResultCode.SIGNUP_DUPLICATED);
            }
            log.info("[报名] 用户 {} 报名活动「{}」(id={})，状态={}",
                    user.getUsername(), activity.getTitle(), activity.getId(), SignupStatus.displayName(initStatus));
            return SignupResultVO.of(record.getId(), activity.getId(), initStatus);
        }

        // 历史记录为「已取消」：不能再次 INSERT（会命中唯一索引），改为条件更新复用原记录，
        // 条件 status = 2 保证并发重复提交时只有一次能把记录恢复成功。
        int reactivated = activitySignupMapper.reactivate(exist.getId(), initStatus, remark);
        if (reactivated == 0) {
            // 记录已被其他并发请求恢复，抛异常回滚本次名额扣减
            throw new BusinessException(ResultCode.SIGNUP_DUPLICATED);
        }
        log.info("[报名] 用户 {} 重新报名活动「{}」(id={})，状态={}",
                user.getUsername(), activity.getTitle(), activity.getId(), SignupStatus.displayName(initStatus));
        return SignupResultVO.of(exist.getId(), activity.getId(), initStatus);
    }

    // ==================== 取消报名 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long signupId) {
        SysUser user = SecurityUtils.getUser();

        ActivitySignup signup = activitySignupMapper.selectById(signupId);
        // 不区分「记录不存在」和「记录不属于自己」，避免通过报名ID探测他人报名数据
        if (signup == null || !user.getId().equals(signup.getUserId())) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND);
        }
        if (!SignupStatus.cancelable(signup.getStatus())) {
            throw new BusinessException(ResultCode.SIGNUP_CANNOT_CANCEL,
                    signup.getStatus() != null && signup.getStatus() == SignupStatus.CHECKED_IN
                            ? "已签到的报名不能取消"
                            : "该报名已取消，请勿重复操作");
        }

        ClubActivity activity = clubActivityMapper.selectById(signup.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        // 活动开始后不再允许取消，避免现场名额统计失效
        if (activity.getStartTime() != null && LocalDateTime.now().isAfter(activity.getStartTime())) {
            throw new BusinessException(ResultCode.SIGNUP_CANNOT_CANCEL, "活动已开始，不能取消报名");
        }

        // ---------- 1. 先原子回补名额 ----------
        // 与报名接口保持相同的加锁顺序（先活动行、后报名行），避免两个方向交错等待造成死锁。
        // decreaseParticipants 自带 current_participants > 0 条件，防止计数被减成负数。
        int released = clubActivityMapper.decreaseParticipants(activity.getId());
        if (released == 0) {
            log.warn("[取消报名] 活动 {} 的 current_participants 已为 0，疑似历史数据不一致", activity.getId());
        }

        // ---------- 2. 再条件更新报名状态 ----------
        // SQL 带 status IN (0,1) 条件：并发重复点击取消时，第二个事务受影响行数为 0，
        // 此时抛异常回滚步骤 1 的名额回补，保证「报名状态」与「活动计数」永远同步。
        int canceled = activitySignupMapper.cancel(signupId, user.getId());
        if (canceled == 0) {
            throw new BusinessException(ResultCode.SIGNUP_CANNOT_CANCEL);
        }

        log.info("[取消报名] 用户 {} 取消活动 {} 的报名记录 {}",
                user.getUsername(), activity.getId(), signupId);
    }

    // ==================== 查询 ====================

    @Override
    public PageResult<SignupVO> pageMySignups(SignupQueryDTO query) {
        validateStatus(query.getStatus());
        // 强制只看自己的报名：clubId / userId 以服务端注入为准，忽略前端传值
        query.setUserId(SecurityUtils.getUserId());
        query.setClubId(null);
        Page<SignupVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<SignupVO> result = activitySignupMapper.selectSignupPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public SignupVO getMySignup(Long activityId) {
        return activitySignupMapper.selectSignupByActivityAndUser(activityId, SecurityUtils.getUserId());
    }

    @Override
    public PageResult<SignupVO> pageClubSignups(SignupQueryDTO query) {
        validateStatus(query.getStatus());
        Club club = requireMyApprovedClub();
        // 强制限定本社团：即使前端伪造 clubId 也会被覆盖，杜绝越权查看其他社团报名名单
        query.setClubId(club.getId());
        query.setUserId(null);
        Page<SignupVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<SignupVO> result = activitySignupMapper.selectSignupPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public PageResult<SignupVO> pageAllSignups(SignupQueryDTO query) {
        validateStatus(query.getStatus());
        // 管理员可查看全校报名，不做社团限制；userId 过滤无业务意义，直接清空
        query.setUserId(null);
        Page<SignupVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<SignupVO> result = activitySignupMapper.selectSignupPage(page, query);
        return PageResult.of(result);
    }

    // ==================== 审核 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int auditSignups(SignupAuditDTO dto) {
        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        String remark = StringUtils.hasText(dto.getAuditRemark()) ? dto.getAuditRemark().trim() : null;
        if (!approved && remark == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "拒绝报名时请填写拒绝原因");
        }

        Club club = requireMyApprovedClub();
        List<Long> ids = dto.getSignupIds().stream().distinct().collect(Collectors.toList());

        // 一次性读出这批报名记录，先做全量校验再写库：
        // 任何一条不属于本社团 / 不是待审核状态，整批直接拒绝，避免出现「审核了一半」的数据
        List<ActivitySignup> signups = activitySignupMapper.selectBatchIds(ids);
        if (signups.size() != ids.size()) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND);
        }

        Set<Long> activityIds = signups.stream()
                .map(ActivitySignup::getActivityId)
                .collect(Collectors.toCollection(HashSet::new));
        Map<Long, ClubActivity> activityMap = clubActivityMapper.selectBatchIds(activityIds).stream()
                .collect(Collectors.toMap(ClubActivity::getId, activity -> activity));

        for (ActivitySignup signup : signups) {
            ClubActivity activity = activityMap.get(signup.getActivityId());
            // 归属校验：只能审核本社团活动的报名，防止伪造报名ID审核其他社团的数据
            if (activity == null || !club.getId().equals(activity.getClubId())) {
                throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "只能审核本社团活动的报名");
            }
            if (!SignupStatus.auditable(signup.getStatus())) {
                throw new BusinessException(ResultCode.SIGNUP_STATUS_INVALID, "仅待审核的报名可以审核，请刷新后重试");
            }
        }

        int targetStatus = approved ? SignupStatus.APPROVED : SignupStatus.REJECTED;

        if (!approved) {
            // 拒绝 = 归还名额（待审核状态也占用名额，不回补会导致名额泄漏）。
            // 先按活动归并数量再一次性批量归还，减少加锁次数；
            // TreeMap 按活动ID升序处理，与报名 / 取消接口保持相同的加锁方向，避免并发批量审核互锁。
            Map<Long, Long> rejectCountMap = signups.stream().collect(Collectors.groupingBy(
                    ActivitySignup::getActivityId, TreeMap::new, Collectors.counting()));
            for (Map.Entry<Long, Long> entry : rejectCountMap.entrySet()) {
                int count = entry.getValue().intValue();
                int released = clubActivityMapper.decreaseParticipantsBy(entry.getKey(), count);
                if (released == 0) {
                    log.warn("[报名审核] 活动 {} 归还 {} 个名额失败，当前计数不足，请检查历史数据一致性",
                            entry.getKey(), count);
                }
            }
        }

        // 条件更新（WHERE status = 0）：若学生在审核期间取消了报名，受影响行数会小于预期，
        // 此时抛异常整批回滚，连同上面已归还的名额一起撤销，保证状态与计数始终一致。
        int rows = activitySignupMapper.auditBatch(ids, targetStatus, remark, LocalDateTime.now());
        if (rows != ids.size()) {
            throw new BusinessException(ResultCode.SIGNUP_STATUS_INVALID, "部分报名状态已变更，请刷新后重试");
        }

        log.info("[报名审核] 社长 {} 批量{}报名 {} 条（社团：{}）",
                SecurityUtils.getUser().getUsername(), approved ? "通过" : "拒绝", rows, club.getName());
        return rows;
    }

    // ==================== 导出 ====================

    @Override
    public List<SignupVO> listSignupsForExport(SignupQueryDTO query) {
        Club club = requireMyApprovedClub();
        if (query.getActivityId() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "请先选择要导出的活动");
        }
        validateStatus(query.getStatus());

        ClubActivity activity = clubActivityMapper.selectById(query.getActivityId());
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        // 权限控制核心：只允许导出「本社团」活动的报名名单。
        // 即使前端把 activityId 改成其他社团的活动，这里也会被拦下。
        if (!club.getId().equals(activity.getClubId())) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "只能导出本社团活动的报名名单");
        }

        // 双重限定：活动已校验归属，这里再用 clubId 兜一层，避免 SQL 层漏筛
        query.setClubId(club.getId());
        query.setUserId(null);

        Long total = activitySignupMapper.countSignups(query);
        if (total == null || total == 0L) {
            throw new BusinessException(ResultCode.SIGNUP_NOT_FOUND, "没有符合条件的报名记录");
        }
        if (total > maxExportRows) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    "导出数据共 " + total + " 条，超过单次上限 " + maxExportRows + " 条，请按审核状态筛选后再导出");
        }
        return activitySignupMapper.selectSignupList(query);
    }

    // ==================== 内部方法 ====================

    /**
     * 当前登录人必须是「已绑定、且社团已通过审核」的社长
     */
    private Club requireMyApprovedClub() {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.PRESIDENT.equals(user.getRole()) || user.getClubId() == null) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "您尚未绑定社团，无法查看报名名单");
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
     * 查询条件中的状态值校验，防止传入非法枚举值导致查不到数据却无提示
     */
    private void validateStatus(Integer status) {
        if (status != null && !SignupStatus.isValid(status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "报名状态筛选值不合法");
        }
    }
}
