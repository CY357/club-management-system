package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.BusinessException;
import com.club.signup.common.ClubStatus;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.dto.AuditDTO;
import com.club.signup.dto.ClubApplyDTO;
import com.club.signup.dto.ClubQueryDTO;
import com.club.signup.dto.ClubUpdateDTO;
import com.club.signup.entity.Club;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.mapper.SysUserMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.ClubService;
import com.club.signup.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 社团业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClubServiceImpl implements ClubService {

    private final ClubMapper clubMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public PageResult<ClubVO> pageApprovedClubs(ClubQueryDTO query) {
        // 学生端强制只看已通过审核的社团，前端传什么状态都不生效
        query.setStatus(ClubStatus.APPROVED);
        Page<ClubVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<ClubVO> result = clubMapper.selectClubPage(page, query);
        return PageResult.of(result);
    }

    @Override
    public ClubVO getApprovedClub(Long clubId) {
        ClubVO club = clubMapper.selectClubDetail(clubId);
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != ClubStatus.APPROVED) {
            throw new BusinessException(ResultCode.CLUB_NOT_APPROVED);
        }
        return club;
    }

    @Override
    public ClubVO getMyClub() {
        SysUser user = SecurityUtils.getUser();
        // 社长：直接按 club_id 取
        if (user.getClubId() != null) {
            ClubVO club = clubMapper.selectClubDetail(user.getClubId());
            if (club != null) {
                return club;
            }
        }
        // 学生：取最近一次提交的申请（可能处于待审核 / 已驳回）
        Club latest = clubMapper.selectOne(new LambdaQueryWrapper<Club>()
                .eq(Club::getPresidentId, user.getId())
                .orderByDesc(Club::getId)
                .last("LIMIT 1"));
        return latest == null ? null : clubMapper.selectClubDetail(latest.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void apply(ClubApplyDTO dto) {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.STUDENT.equals(user.getRole())) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "仅学生可提交社团创建申请");
        }
        if (user.getClubId() != null) {
            throw new BusinessException(ResultCode.CLUB_APPLY_EXISTS);
        }
        // 已有待审核或已通过的申请时不允许重复提交
        Long exists = clubMapper.selectCount(new LambdaQueryWrapper<Club>()
                .eq(Club::getPresidentId, user.getId())
                .in(Club::getStatus, Arrays.asList(ClubStatus.PENDING, ClubStatus.APPROVED)));
        if (exists != null && exists > 0) {
            throw new BusinessException(ResultCode.CLUB_APPLY_EXISTS);
        }
        if (nameExists(dto.getName(), null)) {
            throw new BusinessException(ResultCode.CLUB_NAME_EXISTS);
        }

        Club club = new Club();
        club.setName(dto.getName().trim());
        club.setLogo(StringUtils.hasText(dto.getLogo()) ? dto.getLogo().trim() : null);
        club.setCategory(dto.getCategory().trim());
        club.setIntro(dto.getIntro().trim());
        club.setPresidentId(user.getId());
        club.setPresidentName(user.getRealName());
        club.setMemberCount(0);
        club.setStatus(ClubStatus.PENDING);
        club.setDeleted(0);
        try {
            clubMapper.insert(club);
        } catch (DuplicateKeyException e) {
            // 并发场景由唯一索引 uk_club_name 兜底
            throw new BusinessException(ResultCode.CLUB_NAME_EXISTS);
        }
        log.info("[社团] 学生 {} 提交社团创建申请：{}", user.getUsername(), club.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMyClub(ClubUpdateDTO dto) {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.PRESIDENT.equals(user.getRole()) || user.getClubId() == null) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "仅社团负责人可修改社团信息");
        }
        Club club = clubMapper.selectById(user.getClubId());
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != ClubStatus.APPROVED) {
            throw new BusinessException(ResultCode.CLUB_NOT_APPROVED);
        }
        if (nameExists(dto.getName(), club.getId())) {
            throw new BusinessException(ResultCode.CLUB_NAME_EXISTS);
        }

        Club update = new Club();
        update.setId(club.getId());
        update.setName(dto.getName().trim());
        update.setCategory(dto.getCategory().trim());
        update.setIntro(dto.getIntro().trim());
        update.setLogo(StringUtils.hasText(dto.getLogo()) ? dto.getLogo().trim() : null);
        clubMapper.updateById(update);

        // 社团改名后同步活动所属社团的展示名称（此处仅记录日志，活动查询通过 join 实时取名称）
        log.info("[社团] 负责人 {} 修改社团信息：{}", user.getUsername(), update.getName());
    }

    @Override
    public PageResult<ClubVO> pageAllClubs(ClubQueryDTO query) {
        Page<ClubVO> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<ClubVO> result = clubMapper.selectClubPage(page, query);
        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long clubId, AuditDTO dto) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != ClubStatus.PENDING) {
            throw new BusinessException(ResultCode.CLUB_STATUS_INVALID);
        }

        if (Boolean.TRUE.equals(dto.getApproved())) {
            if (club.getPresidentId() == null) {
                throw new BusinessException(ResultCode.CLUB_STATUS_INVALID, "该社团缺少申请人信息，无法通过审核");
            }
            SysUser applicant = sysUserMapper.selectById(club.getPresidentId());
            if (applicant == null) {
                throw new BusinessException(ResultCode.USER_NOT_FOUND);
            }
            if (RoleConstants.ADMIN.equals(applicant.getRole())) {
                throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "管理员账号不能成为社团负责人");
            }
            if (applicant.getClubId() != null && !applicant.getClubId().equals(club.getId())) {
                throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "该申请人已绑定其他社团");
            }

            clubMapper.update(null, new LambdaUpdateWrapper<Club>()
                    .eq(Club::getId, club.getId())
                    .set(Club::getStatus, ClubStatus.APPROVED)
                    .set(Club::getRejectReason, null));

            // 申请人升级为社团负责人并绑定社团，形成「申请-审核-授权」闭环
            sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getId, applicant.getId())
                    .set(SysUser::getRole, RoleConstants.PRESIDENT)
                    .set(SysUser::getClubId, club.getId()));

            log.info("[社团] 管理员 {} 通过社团「{}」创建申请，申请人 {} 已升级为社长",
                    SecurityUtils.getUser().getUsername(), club.getName(), applicant.getUsername());
        } else {
            if (!StringUtils.hasText(dto.getReason())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "请填写驳回原因");
            }
            clubMapper.update(null, new LambdaUpdateWrapper<Club>()
                    .eq(Club::getId, club.getId())
                    .set(Club::getStatus, ClubStatus.REJECTED)
                    .set(Club::getRejectReason, dto.getReason().trim()));

            log.info("[社团] 管理员 {} 驳回社团「{}」创建申请：{}",
                    SecurityUtils.getUser().getUsername(), club.getName(), dto.getReason());
        }
    }

    /**
     * 社团名称是否已被占用（excludeId 用于修改时排除自身）
     */
    private boolean nameExists(String name, Long excludeId) {
        if (!StringUtils.hasText(name)) {
            return false;
        }
        LambdaQueryWrapper<Club> wrapper = new LambdaQueryWrapper<Club>().eq(Club::getName, name.trim());
        if (excludeId != null) {
            wrapper.ne(Club::getId, excludeId);
        }
        List<Club> list = clubMapper.selectList(wrapper);
        return !list.isEmpty();
    }
}
