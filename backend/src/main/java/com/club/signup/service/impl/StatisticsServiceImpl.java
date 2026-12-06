package com.club.signup.service.impl;

import com.club.signup.common.BusinessException;
import com.club.signup.common.ClubStatus;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.entity.Club;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.ClubMapper;
import com.club.signup.mapper.StatisticsMapper;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.StatisticsService;
import com.club.signup.vo.ActivityStatisticsVO;
import com.club.signup.vo.ClubStatisticsVO;
import com.club.signup.vo.EChartsVO;
import com.club.signup.vo.OverviewStatisticsVO;
import com.club.signup.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据统计业务实现
 * <p>
 * 说明：
 * <ol>
 *   <li>比率类指标由 VO 的派生 getter 计算（参与率 = 签到 / 应到），SQL 只返回原始计数，
 *       与签到模块的统计口径完全一致；</li>
 *   <li>社长视角的 clubId 在 Service 内部解析，Controller 不暴露该参数，从入口杜绝越权；</li>
 *   <li>月度趋势会把区间内没有数据的月份补 0，保证 ECharts x 轴连续。</li>
 * </ol>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    /** 明细默认条数 */
    private static final int DEFAULT_LIMIT = 10;

    /** 明细最大条数，防止一次拉取过多类目导致图表不可读 */
    private static final int MAX_LIMIT = 50;

    /** 趋势默认月份数 */
    private static final int DEFAULT_MONTHS = 12;

    /** 趋势最大月份数 */
    private static final int MAX_MONTHS = 24;

    private static final String UNIT_COUNT = "个";
    private static final String UNIT_PERSON = "人";
    private static final String UNIT_SIGNUP = "人次";
    private static final String UNIT_PERCENT = "%";

    private final StatisticsMapper statisticsMapper;
    private final ClubMapper clubMapper;

    // ==================== 管理员：全校视角 ====================

    @Override
    public OverviewStatisticsVO getOverview() {
        return buildOverview(null);
    }

    @Override
    public EChartsVO<ClubStatisticsVO> getClubStatistics(Integer limit) {
        List<ClubStatisticsVO> rows = statisticsMapper.selectClubStatistics(normalizeLimit(limit));

        EChartsVO<ClubStatisticsVO> chart = EChartsVO.of(rows);
        chart.setCategories(rows.stream().map(ClubStatisticsVO::getClubName).collect(Collectors.toList()));
        chart.addSeries("活动数量",
                rows.stream().map(r -> toDecimal(r.getActivityCount())).collect(Collectors.toList()), UNIT_COUNT);
        chart.addSeries("报名人次",
                rows.stream().map(r -> toDecimal(r.getSignupCount())).collect(Collectors.toList()), UNIT_SIGNUP);
        chart.addSeries("签到人次",
                rows.stream().map(r -> toDecimal(r.getCheckinCount())).collect(Collectors.toList()), UNIT_SIGNUP);
        chart.addSeries("参与率",
                rows.stream().map(ClubStatisticsVO::getParticipateRate).collect(Collectors.toList()), UNIT_PERCENT);

        // 饼图：各社团报名人次占比
        for (ClubStatisticsVO row : rows) {
            chart.addPie(row.getClubName(), toDecimal(row.getSignupCount()));
        }
        return chart;
    }

    @Override
    public EChartsVO<ActivityStatisticsVO> getActivityStatistics(Long clubId, Integer limit) {
        List<ActivityStatisticsVO> rows = statisticsMapper.selectActivityStatistics(clubId, normalizeLimit(limit));

        EChartsVO<ActivityStatisticsVO> chart = EChartsVO.of(rows);
        chart.setCategories(rows.stream().map(ActivityStatisticsVO::getActivityTitle).collect(Collectors.toList()));
        chart.addSeries("报名人数",
                rows.stream().map(r -> toDecimal(r.getSignupCount())).collect(Collectors.toList()), UNIT_PERSON);
        chart.addSeries("签到人数",
                rows.stream().map(r -> toDecimal(r.getCheckinCount())).collect(Collectors.toList()), UNIT_PERSON);
        chart.addSeries("参与率",
                rows.stream().map(ActivityStatisticsVO::getParticipateRate).collect(Collectors.toList()), UNIT_PERCENT);

        // 饼图：各活动签到人数占比
        for (ActivityStatisticsVO row : rows) {
            chart.addPie(row.getActivityTitle(), toDecimal(row.getCheckinCount()));
        }
        return chart;
    }

    @Override
    public EChartsVO<TrendPointVO> getMonthlyTrend(Long clubId, Integer months) {
        int range = normalizeMonths(months);
        YearMonth start = YearMonth.now().minusMonths(range - 1L);
        LocalDateTime fromTime = start.atDay(1).atStartOfDay();

        List<TrendPointVO> dbRows = statisticsMapper.selectMonthlyTrend(clubId, fromTime);
        Map<String, TrendPointVO> index = new HashMap<>(dbRows.size());
        for (TrendPointVO point : dbRows) {
            index.put(point.getMonth(), point);
        }

        // 补齐区间内没有数据的月份，保证月份轴连续
        List<TrendPointVO> rows = new ArrayList<>(range);
        for (int i = 0; i < range; i++) {
            String month = start.plusMonths(i).toString();
            TrendPointVO point = index.get(month);
            rows.add(point == null ? new TrendPointVO(month, 0L, 0L) : point);
        }

        EChartsVO<TrendPointVO> chart = EChartsVO.of(rows);
        chart.setCategories(rows.stream().map(TrendPointVO::getMonth).collect(Collectors.toList()));
        chart.addSeries("报名人次",
                rows.stream().map(r -> toDecimal(r.getSignupCount())).collect(Collectors.toList()), UNIT_SIGNUP);
        chart.addSeries("签到人次",
                rows.stream().map(r -> toDecimal(r.getCheckinCount())).collect(Collectors.toList()), UNIT_SIGNUP);
        return chart;
    }

    // ==================== 社长：本社团视角 ====================

    @Override
    public OverviewStatisticsVO getMyClubOverview() {
        return buildOverview(requireMyApprovedClub().getId());
    }

    @Override
    public EChartsVO<ActivityStatisticsVO> getMyClubActivityStatistics(Integer limit) {
        return getActivityStatistics(requireMyApprovedClub().getId(), limit);
    }

    @Override
    public EChartsVO<TrendPointVO> getMyClubMonthlyTrend(Integer months) {
        return getMonthlyTrend(requireMyApprovedClub().getId(), months);
    }

    // ==================== 内部方法 ====================

    private OverviewStatisticsVO buildOverview(Long clubId) {
        OverviewStatisticsVO overview = statisticsMapper.selectOverview(clubId);
        if (overview == null) {
            overview = new OverviewStatisticsVO();
        }
        Long clubCount = statisticsMapper.selectClubCount(clubId);
        overview.setClubCount(clubCount == null ? 0L : clubCount);
        if (overview.getActivityCount() == null) {
            overview.setActivityCount(0L);
        }
        if (overview.getSignupCount() == null) {
            overview.setSignupCount(0L);
        }
        if (overview.getShouldAttend() == null) {
            overview.setShouldAttend(0L);
        }
        if (overview.getCheckinCount() == null) {
            overview.setCheckinCount(0L);
        }
        log.debug("[统计] clubId={} 活动 {} 个，报名 {} 人次，签到 {} 人次",
                clubId, overview.getActivityCount(), overview.getSignupCount(), overview.getCheckinCount());
        return overview;
    }

    /**
     * 当前登录人必须是「已绑定、且社团已通过审核」的社长
     */
    private Club requireMyApprovedClub() {
        SysUser user = SecurityUtils.getUser();
        if (!RoleConstants.PRESIDENT.equals(user.getRole()) || user.getClubId() == null) {
            throw new BusinessException(ResultCode.OPERATION_FORBIDDEN, "您尚未绑定社团，无法查看统计");
        }
        Club club = clubMapper.selectById(user.getClubId());
        if (club == null) {
            throw new BusinessException(ResultCode.CLUB_NOT_FOUND);
        }
        if (club.getStatus() == null || club.getStatus() != ClubStatus.APPROVED) {
            throw new BusinessException(ResultCode.CLUB_NOT_APPROVED);
        }
        return club;
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }

    private int normalizeMonths(Integer months) {
        if (months == null || months < 1) {
            return DEFAULT_MONTHS;
        }
        return Math.min(months, MAX_MONTHS);
    }

    private BigDecimal toDecimal(Long value) {
        return BigDecimal.valueOf(value == null ? 0L : value);
    }
}
