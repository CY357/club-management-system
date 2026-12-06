package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.ActivityCheckinDTO;
import com.club.signup.dto.CheckinDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.vo.CheckinResultVO;
import com.club.signup.vo.CheckinStatsVO;
import com.club.signup.vo.SignupVO;

/**
 * 活动签到业务接口
 * <p>
 * 分两类调用方：
 * - 社长：开启 / 关闭签到（设置有效时间）、查看本社团活动的签到名单与签到率
 * - 学生：在有效时间内提交签到
 * <p>
 * 签到只修改报名记录（status 1 -> 3、写入 sign_time），不影响活动名额计数。
 */
public interface CheckinService {

    /**
     * 开启 / 修改活动签到时间窗（仅本社团社长）
     *
     * @param activityId 活动ID
     * @param dto        签到开始 / 截止时间
     */
    void openCheckin(Long activityId, ActivityCheckinDTO dto);

    /**
     * 关闭活动签到（清空签到时间窗，已产生的签到记录保持不变）
     */
    void closeCheckin(Long activityId);

    /**
     * 学生签到：校验签到时间窗、活动状态、报名状态后写入签到时间
     *
     * @param dto 活动ID
     * @return 签到结果（活动、签到时间、签到状态）
     */
    CheckinResultVO checkin(CheckinDTO dto);

    /**
     * 本社团某活动的签到名单分页（只含已通过 / 已签到，未签到排前面）
     */
    PageResult<SignupVO> pageActivityCheckins(SignupQueryDTO query);

    /**
     * 本社团某活动的签到率统计
     */
    CheckinStatsVO getCheckinStats(Long activityId);
}
