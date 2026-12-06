package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.service.StatisticsService;
import com.club.signup.vo.ActivityStatisticsVO;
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
 * 数据统计接口（社团负责人，仅 PRESIDENT）
 * <p>
 * GET /api/president/statistics/overview    本社团总览
 * GET /api/president/statistics/activities  本社团活动维度统计
 * GET /api/president/statistics/trend       本社团按月报名趋势
 * <p>
 * 权限隔离说明：接口不接收 clubId 参数，社团范围由 Service 按当前登录社长解析，
 * 即使伪造参数也无法查看其他社团数据；
 * 若账号未绑定社团或社团未通过审核，返回 2002 / 1007 业务码。
 */
@RestController
@RequestMapping("/api/president/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRESIDENT')")
public class PresidentStatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    public Result<OverviewStatisticsVO> overview() {
        return Result.success(statisticsService.getMyClubOverview());
    }

    /**
     * @param limit 类目数量上限，默认 10、最大 50
     */
    @GetMapping("/activities")
    public Result<EChartsVO<ActivityStatisticsVO>> activities(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getMyClubActivityStatistics(limit));
    }

    /**
     * @param months 最近几个月，默认 12、范围 1~24
     */
    @GetMapping("/trend")
    public Result<EChartsVO<TrendPointVO>> trend(
            @RequestParam(required = false, defaultValue = "12") Integer months) {
        return Result.success(statisticsService.getMyClubMonthlyTrend(months));
    }
}
