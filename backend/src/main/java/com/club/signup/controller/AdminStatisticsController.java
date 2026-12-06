package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.service.StatisticsService;
import com.club.signup.vo.ActivityStatisticsVO;
import com.club.signup.vo.ClubStatisticsVO;
import com.club.signup.vo.EChartsVO;
import com.club.signup.vo.OverviewStatisticsVO;
import com.club.signup.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计接口（管理员，仅 ADMIN）
 * <p>
 * GET /api/admin/statistics/overview      全校总览（社团数 / 活动数 / 报名人次 / 签到人次 / 参与率）
 * GET /api/admin/statistics/clubs         社团维度（各社团活动数、报名人次、参与率 + 柱状图 + 报名占比饼图）
 * GET /api/admin/statistics/activities    活动维度（可传 clubId 只看某社团）
 * GET /api/admin/statistics/trend         按月报名趋势（可传 clubId 只看某社团）
 * <p>
 * 权限：URL 级 /api/admin/** 要求 ADMIN，方法级 @PreAuthorize 双保险。
 */
@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 全校总览
     */
    @GetMapping("/overview")
    public Result<OverviewStatisticsVO> overview() {
        return Result.success(statisticsService.getOverview());
    }

    /**
     * 社团维度统计：活动数量、报名人次、参与率
     *
     * @param limit 类目数量上限，默认 10、最大 50（按报名人次倒序取前 N 个社团）
     */
    @GetMapping("/clubs")
    public Result<EChartsVO<ClubStatisticsVO>> clubs(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getClubStatistics(limit));
    }

    /**
     * 活动维度统计：报名人数、签到人数、实际参与率
     *
     * @param clubId 社团ID，为空表示全校
     * @param limit  类目数量上限，默认 10、最大 50
     */
    @GetMapping("/activities")
    public Result<EChartsVO<ActivityStatisticsVO>> activities(
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getActivityStatistics(clubId, limit));
    }

    /**
     * 时间维度：按月统计报名人次趋势
     *
     * @param clubId 社团ID，为空表示全校
     * @param months 最近几个月，默认 12、范围 1~24
     */
    @GetMapping("/trend")
    public Result<EChartsVO<TrendPointVO>> trend(
            @RequestParam(required = false) Long clubId,
            @RequestParam(required = false, defaultValue = "12") Integer months) {
        return Result.success(statisticsService.getMonthlyTrend(clubId, months));
    }
}
