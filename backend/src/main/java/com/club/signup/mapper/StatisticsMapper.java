package com.club.signup.mapper;

import com.club.signup.vo.ActivityStatisticsVO;
import com.club.signup.vo.ClubStatisticsVO;
import com.club.signup.vo.OverviewStatisticsVO;
import com.club.signup.vo.TrendPointVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据统计聚合查询（只读）
 * <p>
 * 与业务 Mapper 分开，避免统计 SQL 混入 CRUD 接口。
 * 所有方法只返回原始计数，比率类指标统一由 VO 的派生 getter 计算，
 * 保证「签到率 / 参与率」的口径在 Java 侧只有一处定义（与 CheckinStatsVO 一致）。
 * <p>
 * 统计口径：
 * <ul>
 *   <li>有效报名 = activity_signup.status IN (0 待审核, 1 已通过, 3 已签到)，不含已取消(2)、已驳回(4)</li>
 *   <li>应到人数 = status IN (1, 3)</li>
 *   <li>实到人数 = status = 3（已签到）</li>
 *   <li>只统计对外可见的活动：club_activity.status IN (2 已发布, 3 进行中, 4 已结束)</li>
 * </ul>
 */
public interface StatisticsMapper {

    /**
     * 已通过审核的社团数量（管理员看全校；传 clubId 时用于社长视角，恒为 1）
     *
     * @param clubId 社团ID，为空表示全校
     * @return 社团数
     */
    Long selectClubCount(@Param("clubId") Long clubId);

    /**
     * 总览：活动数 / 有效报名人次 / 应到人次 / 实到人次
     *
     * @param clubId 社团ID，为空表示全校
     * @return 原始计数，无数据时各计数为 0
     */
    OverviewStatisticsVO selectOverview(@Param("clubId") Long clubId);

    /**
     * 社团维度统计：每个社团的活动数、报名人次、签到人次
     *
     * @param limit 返回条数上限（按报名人次倒序）
     * @return 明细列表
     */
    List<ClubStatisticsVO> selectClubStatistics(@Param("limit") Integer limit);

    /**
     * 活动维度统计：单个活动的报名人数、签到人数
     *
     * @param clubId 社团ID，为空表示全校
     * @param limit  返回条数上限（按报名人数倒序）
     * @return 明细列表
     */
    List<ActivityStatisticsVO> selectActivityStatistics(@Param("clubId") Long clubId,
                                                        @Param("limit") Integer limit);

    /**
     * 按月统计报名人次趋势
     *
     * @param clubId   社团ID，为空表示全校
     * @param fromTime 统计起始时间（含），Service 会补零缺失月份
     * @return 已有数据的月份点（可能不连续）
     */
    List<TrendPointVO> selectMonthlyTrend(@Param("clubId") Long clubId,
                                          @Param("fromTime") LocalDateTime fromTime);
}
