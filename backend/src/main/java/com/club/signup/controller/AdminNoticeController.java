package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.NoticeDTO;
import com.club.signup.dto.NoticeQueryDTO;
import com.club.signup.service.NoticeService;
import com.club.signup.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 管理员端：系统公告管理（仅 ADMIN）
 * <p>
 * GET    /api/admin/notices            公告分页（含已下线，可按状态 / 可见范围 / 关键字筛选）
 * POST   /api/admin/notices            发布公告
 * PUT    /api/admin/notices/{id}       编辑公告
 * PUT    /api/admin/notices/{id}/status 上线 / 下线
 * DELETE /api/admin/notices/{id}       删除公告（逻辑删除）
 */
@RestController
@RequestMapping("/api/admin/notices")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminNoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<PageResult<NoticeVO>> page(NoticeQueryDTO query) {
        return Result.success(noticeService.pageNotices(query));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody NoticeDTO dto) {
        return Result.success("公告已发布", noticeService.createNotice(dto));
    }

    @PutMapping("/{id:\\d+}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody NoticeDTO dto) {
        noticeService.updateNotice(id, dto);
        return Result.success("公告已更新", null);
    }

    @PutMapping("/{id:\\d+}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        noticeService.updateStatus(id, status);
        return Result.success(status != null && status == 1 ? "公告已上线" : "公告已下线", null);
    }

    @DeleteMapping("/{id:\\d+}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success("公告已删除", null);
    }
}
