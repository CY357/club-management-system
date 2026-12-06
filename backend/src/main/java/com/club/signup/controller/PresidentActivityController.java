package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.dto.ActivitySaveDTO;
import com.club.signup.service.ActivityService;
import com.club.signup.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 活动管理接口（社团负责人，仅 PRESIDENT）
 * <p>
 * GET    /api/president/activities            本社团活动分页（可按状态筛选）
 * GET    /api/president/activities/{id}       活动详情（含草稿等非公开状态）
 * POST   /api/president/activities            发布活动（submit=false 存草稿，true 直接提交审核）
 * PUT    /api/president/activities/{id}       编辑活动
 * POST   /api/president/activities/{id}/submit   提交审核
 * POST   /api/president/activities/{id}/offline  下架
 * DELETE /api/president/activities/{id}       删除草稿 / 已驳回活动
 */
@RestController
@RequestMapping("/api/president/activities")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRESIDENT')")
public class PresidentActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<PageResult<ActivityVO>> page(ActivityQueryDTO query) {
        return Result.success(activityService.pageMyActivities(query));
    }

    @GetMapping("/{id:\\d+}")
    public Result<ActivityVO> detail(@PathVariable Long id) {
        return Result.success(activityService.getMyActivityDetail(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody ActivitySaveDTO dto) {
        Long id = activityService.createActivity(dto);
        return Result.success(Boolean.TRUE.equals(dto.getSubmit()) ? "活动已提交审核" : "活动草稿已保存", id);
    }

    @PutMapping("/{id:\\d+}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ActivitySaveDTO dto) {
        activityService.updateActivity(id, dto);
        return Result.success("活动已更新", null);
    }

    @PostMapping("/{id:\\d+}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        activityService.submitAudit(id);
        return Result.success("已提交审核，请等待管理员处理", null);
    }

    @PostMapping("/{id:\\d+}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        activityService.offlineActivity(id);
        return Result.success("活动已下架", null);
    }

    @DeleteMapping("/{id:\\d+}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success("活动已删除", null);
    }
}
