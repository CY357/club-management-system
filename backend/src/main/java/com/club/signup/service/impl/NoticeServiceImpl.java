package com.club.signup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.signup.common.BusinessException;
import com.club.signup.common.PageResult;
import com.club.signup.common.ResultCode;
import com.club.signup.dto.NoticeDTO;
import com.club.signup.dto.NoticeQueryDTO;
import com.club.signup.entity.Notice;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.NoticeMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.NoticeService;
import com.club.signup.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统公告业务实现
 * <p>
 * 可见性规则：公告 targetRole 为 ALL 时所有人可见，否则只对对应角色可见；
 * 已下线的公告仅管理员在管理端可见。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl implements NoticeService {

    private static final String ROLE_ALL = "ALL";

    private final NoticeMapper noticeMapper;

    @Override
    public PageResult<NoticeVO> pageNotices(NoticeQueryDTO query) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like(Notice::getTitle, keyword).or().like(Notice::getContent, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(Notice::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getTargetRole())) {
            wrapper.eq(Notice::getTargetRole, query.getTargetRole());
        }
        wrapper.orderByDesc(Notice::getStatus).orderByDesc(Notice::getCreateTime);

        Page<Notice> page = new Page<>(normalizePageNum(query.getPageNum()), normalizePageSize(query.getPageSize()));
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        List<NoticeVO> records = result.getRecords().stream().map(NoticeVO::of).collect(Collectors.toList());
        return PageResult.of(result, records);
    }

    @Override
    public PageResult<NoticeVO> pageVisibleNotices(NoticeQueryDTO query) {
        SysUser user = SecurityUtils.getUser();
        String role = user.getRole();

        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getStatus, 1);
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.like(Notice::getTitle, keyword).or().like(Notice::getContent, keyword));
        }
        // 管理员可见全部已发布公告；其他角色只见 ALL 与自己角色的公告
        if (!"ADMIN".equals(role)) {
            wrapper.and(w -> w.eq(Notice::getTargetRole, ROLE_ALL).or().eq(Notice::getTargetRole, role));
        }
        wrapper.orderByDesc(Notice::getCreateTime);

        Page<Notice> page = new Page<>(normalizePageNum(query.getPageNum()), normalizePageSize(query.getPageSize()));
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        List<NoticeVO> records = result.getRecords().stream().map(NoticeVO::of).collect(Collectors.toList());
        return PageResult.of(result, records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createNotice(NoticeDTO dto) {
        Notice notice = new Notice();
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent().trim());
        notice.setTargetRole(StringUtils.hasText(dto.getTargetRole()) ? dto.getTargetRole() : ROLE_ALL);
        notice.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());

        SysUser publisher = SecurityUtils.getUser();
        notice.setPublisherId(publisher.getId());
        notice.setPublisherName(StringUtils.hasText(publisher.getRealName())
                ? publisher.getRealName() : publisher.getUsername());

        noticeMapper.insert(notice);
        log.info("[公告] 管理员 {} 发布公告「{}」", publisher.getUsername(), notice.getTitle());
        return notice.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNotice(Long id, NoticeDTO dto) {
        Notice notice = requireNotice(id);
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent().trim());
        if (StringUtils.hasText(dto.getTargetRole())) {
            notice.setTargetRole(dto.getTargetRole());
        }
        if (dto.getStatus() != null) {
            notice.setStatus(dto.getStatus());
        }
        noticeMapper.updateById(notice);
        log.info("[公告] 公告 {} 已更新", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "公告状态只能是 0 下线或 1 发布");
        }
        Notice notice = requireNotice(id);
        notice.setStatus(status);
        noticeMapper.updateById(notice);
        log.info("[公告] 公告 {} 状态更新为 {}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Long id) {
        requireNotice(id);
        noticeMapper.deleteById(id);
        log.info("[公告] 公告 {} 已删除", id);
    }

    private Notice requireNotice(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在或已删除");
        }
        return notice;
    }

    private int normalizePageNum(Integer pageNum) {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
