package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.ActivityCheckinDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.service.CheckinService;
import com.club.signup.vo.CheckinStatsVO;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 签到管理接口（社团负责人，仅 PRESIDENT）
 * <p>
 * PUT    /api/president/checkins/activity/{activityId}        开启 / 修改签到时间窗
 * DELETE /api/president/checkins/activity/{activityId}        关闭签到
 * GET    /api/president/checkins?activityId=&status=&keyword= 打卡名单分页（已通过 / 已签到）
 * GET    /api/president/checkins/statistics/{activityId}      签到率统计
 * <p>
 * 所有接口的数据范围都限定在「当前登录社长的社团」，跨社团访问返回 3011。
 */
@RestController
@RequestMapping("/api/president/checkins")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRESIDENT')")
public class PresidentCheckinController {

    private final CheckinService checkinService;

    /**
     * 开启 / 修改签到时间窗（重复调用即覆盖上一次设置）
     */
    @PutMapping("/activity/{activityId:\\d+}")
    public Result<Void> open(@PathVariable Long activityId, @Valid @RequestBody ActivityCheckinDTO dto) {
        checkinService.openCheckin(activityId, dto);
        return Result.success("签到已开启", null);
    }

    /**
     * 提前结束签到：清空时间窗，学生端立即无法再签到（已签到记录保留）
     */
    @DeleteMapping("/activity/{activityId:\\d+}")
    public Result<Void> close(@PathVariable Long activityId) {
        checkinService.closeCheckin(activityId);
        return Result.success("签到已关闭", null);
    }

    /**
     * 签到名单：只返回应到名单（已通过未签到 + 已签到），未签到排在前面便于现场点名
     */
    @GetMapping
    public Result<PageResult<SignupVO>> page(SignupQueryDTO query) {
        return Result.success(checkinService.pageActivityCheckins(query));
    }

    /**
     * 签到率统计：应到 / 实到 / 未到 / 签到率
     */
    @GetMapping("/statistics/{activityId:\\d+}")
    public Result<CheckinStatsVO> statistics(@PathVariable Long activityId) {
        return Result.success(checkinService.getCheckinStats(activityId));
    }
}
