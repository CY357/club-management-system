package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.dto.AuditDTO;
import com.club.signup.service.ActivityService;
import com.club.signup.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 管理员端：活动审核（仅 ADMIN）
 * <p>
 * GET  /api/admin/activities                全部活动分页（可按社团、状态、关键字筛选）
 * PUT  /api/admin/activities/{id}/audit     审核活动（通过后学生即可见）
 * POST /api/admin/activities/refresh-status 手动触发活动状态流转（演示 / 运维用）
 */
@RestController
@RequestMapping("/api/admin/activities")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<PageResult<ActivityVO>> page(ActivityQueryDTO query) {
        return Result.success(activityService.pageAdminActivities(query));
    }

    @PutMapping("/{id:\\d+}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        activityService.auditActivity(id, dto);
        return Result.success(Boolean.TRUE.equals(dto.getApproved()) ? "活动已审核通过并发布" : "活动已驳回", null);
    }

    @PostMapping("/refresh-status")
    public Result<Integer> refreshStatus() {
        return Result.success("活动状态已刷新", activityService.refreshTimeBasedStatus());
    }
}
