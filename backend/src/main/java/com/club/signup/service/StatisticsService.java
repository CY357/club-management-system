package com.club.signup.service;

import com.club.signup.vo.ActivityStatisticsVO;
import com.club.signup.vo.ClubStatisticsVO;
import com.club.signup.vo.EChartsVO;
import com.club.signup.vo.OverviewStatisticsVO;
import com.club.signup.vo.TrendPointVO;

/**
 * 数据统计业务接口
 * <p>
 * 权限隔离：
 * <ul>
 *   <li>管理员：调用 getOverview / getClubStatistics / getActivityStatistics(null, ...) 查看全校</li>
 *   <li>社长：调用 getMyClub* 系列，Service 内部按当前登录人解析社团并校验社团已通过审核，
 *       只返回本社团数据，入参中不接收 clubId，避免越权查询</li>
 * </ul>
 * 所有出参都是「明细行 + ECharts 图表数据」的组合，前端可直接渲染柱状图 / 饼图。
 */
public interface StatisticsService {

    // ==================== 管理员：全校视角 ====================

    /**
     * 全校总览：社团数、活动数、报名人次、签到人次、整体参与率
     */
    OverviewStatisticsVO getOverview();

    /**
     * 社团维度：各社团活动数量、报名人次、签到人次、参与率（柱状图 + 报名占比饼图）
     *
     * @param limit 返回条数上限（默认 10，最大 50）
     */
    EChartsVO<ClubStatisticsVO> getClubStatistics(Integer limit);

    /**
     * 活动维度：单个活动的报名人数、签到人数、参与率
     *
     * @param clubId 社团ID，为空表示全校
     * @param limit  返回条数上限（默认 10，最大 50）
     */
    EChartsVO<ActivityStatisticsVO> getActivityStatistics(Long clubId, Integer limit);

    /**
     * 时间维度：按月统计报名人次趋势（缺失月份补 0）
     *
     * @param clubId 社团ID，为空表示全校
     * @param months 统计最近几个月（默认 12，范围 1~24）
     */
    EChartsVO<TrendPointVO> getMonthlyTrend(Long clubId, Integer months);

    // ==================== 社长：本社团视角 ====================

    /**
     * 本社团总览
     */
    OverviewStatisticsVO getMyClubOverview();

    /**
     * 本社团活动维度统计
     */
    EChartsVO<ActivityStatisticsVO> getMyClubActivityStatistics(Integer limit);

    /**
     * 本社团月度报名趋势
     */
    EChartsVO<TrendPointVO> getMyClubMonthlyTrend(Integer months);
}
