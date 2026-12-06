package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.BusinessException;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.dto.UserQueryDTO;
import com.club.signup.entity.Club;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.mapper.SysUserMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.AdminUserService;
import com.club.signup.vo.AdminUserVO;
import com.club.signup.vo.ClubOptionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员端用户管理业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    /** 社团状态：已通过审核 */
    private static final int CLUB_STATUS_APPROVED = 1;

    private final SysUserMapper sysUserMapper;
    private final ClubMapper clubMapper;

    @Override
    public PageResult<AdminUserVO> pageUsers(UserQueryDTO query) {
        if (StringUtils.hasText(query.getRole()) && !isValidRole(query.getRole())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色筛选值不合法");
        }
        Page<AdminUserVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<AdminUserVO> result = sysUserMapper.selectUserPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public AdminUserVO getUserDetail(Long userId) {
        SysUser user = requireUser(userId);
        String clubName = null;
        if (user.getClubId() != null) {
            Club club = clubMapper.selectById(user.getClubId());
            clubName = club == null ? null : club.getName();
        }
        return AdminUserVO.of(user, clubName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.USER_STATUS_INVALID);
        }
        SysUser user = requireUser(userId);
        if (user.getId().equals(SecurityUtils.getUserId())) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "不能修改自己的账号状态");
        }
        if (RoleConstants.ADMIN.equals(user.getRole())) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "不能禁用管理员账号");
        }
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getStatus, status));
        log.info("[用户管理] {} 将账号 {} 状态改为 {}", SecurityUtils.getUser().getUsername(), user.getUsername(),
                status == 1 ? "正常" : "禁用");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPresident(Long userId, Long clubId) {
        SysUser user = requireUser(userId);
        if (RoleConstants.ADMIN.equals(user.getRole())) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "不能将管理员设置为社团负责人");
        }

        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != CLUB_STATUS_APPROVED) {
            throw new BusinessException(ResultCode.CLUB_NOT_APPROVED);
        }
        // 一个社团只能有一位负责人：已被他人占用时要求先解除绑定
        if (club.getPresidentId() != null && !club.getPresidentId().equals(userId)) {
            throw new BusinessException(ResultCode.CLUB_PRESIDENT_EXISTS,
                    "该社团已绑定负责人：" + (club.getPresidentName() == null ? "其他用户" : club.getPresidentName()));
        }

        // 换绑场景：先解除该用户在原社团的负责人身份，避免出现「一人负责两个社团」
        if (user.getClubId() != null && !user.getClubId().equals(clubId)) {
            clubMapper.update(null, new LambdaUpdateWrapper<Club>()
                    .eq(Club::getId, user.getClubId())
                    .eq(Club::getPresidentId, userId)
                    .set(Club::getPresidentId, null)
                    .set(Club::getPresidentName, null));
        }

        // 1) 用户侧：升级为社长并绑定社团
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getRole, RoleConstants.PRESIDENT)
                .set(SysUser::getClubId, clubId));

        // 2) 社团侧：回写负责人，保证双向一致
        clubMapper.update(null, new LambdaUpdateWrapper<Club>()
                .eq(Club::getId, clubId)
                .set(Club::getPresidentId, userId)
                .set(Club::getPresidentName, user.getRealName()));

        log.info("[用户管理] 管理员 {} 将用户 {} 设置为社团「{}」负责人",
                SecurityUtils.getUser().getUsername(), user.getUsername(), club.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokePresident(Long userId) {
        SysUser user = requireUser(userId);
        if (!RoleConstants.PRESIDENT.equals(user.getRole())) {
            throw new BusinessException(ResultCode.NOT_PRESIDENT);
        }

        // 解除社团侧绑定（按 president_id 兜住历史脏数据）
        clubMapper.update(null, new LambdaUpdateWrapper<Club>()
                .eq(Club::getPresidentId, userId)
                .set(Club::getPresidentId, null)
                .set(Club::getPresidentName, null));

        // 用户降级为学生并清空社团字段
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getRole, RoleConstants.STUDENT)
                .set(SysUser::getClubId, null));

        log.info("[用户管理] 管理员 {} 撤销用户 {} 的社团负责人身份",
                SecurityUtils.getUser().getUsername(), user.getUsername());
    }

    @Override
    public List<ClubOptionVO> listClubOptions() {
        List<Club> clubs = clubMapper.selectList(new LambdaQueryWrapper<Club>()
                .eq(Club::getStatus, CLUB_STATUS_APPROVED)
                .orderByAsc(Club::getId));
        return clubs.stream().map(ClubOptionVO::of).collect(Collectors.toList());
    }

    /**
     * 查询用户，不存在直接抛业务异常
     */
    private SysUser requireUser(Long userId) {
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    private boolean isValidRole(String role) {
        return RoleConstants.STUDENT.equals(role)
                || RoleConstants.PRESIDENT.equals(role)
                || RoleConstants.ADMIN.equals(role);
    }
}
