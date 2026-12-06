package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.service.ActivityService;
import com.club.signup.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 活动接口（学生端 / 公开浏览）
 * <p>
 * GET /api/activities        活动分页列表（默认仅「报名中」，可指定 2/3/4）
 * GET /api/activities/{id}   活动详情（草稿、待审核、已驳回、已下架不可见）
 */
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<PageResult<ActivityVO>> page(ActivityQueryDTO query) {
        return Result.success(activityService.pageStudentActivities(query));
    }

    @GetMapping("/{id:\\d+}")
    public Result<ActivityVO> detail(@PathVariable Long id) {
        return Result.success(activityService.getStudentActivityDetail(id));
    }
}
