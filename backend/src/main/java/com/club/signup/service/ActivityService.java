package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.dto.ActivitySaveDTO;
import com.club.signup.dto.AuditDTO;
import com.club.signup.vo.ActivityVO;

/**
 * 活动业务接口
 */
public interface ActivityService {

    /**
     * 学生端活动列表：只返回已审核通过并对外展示的活动（默认仅「报名中」）
     */
    PageResult<ActivityVO> pageStudentActivities(ActivityQueryDTO query);

    /**
     * 学生端活动详情
     */
    ActivityVO getStudentActivityDetail(Long activityId);

    /**
     * 社长端活动列表：仅本社团活动，可按状态筛选
     */
    PageResult<ActivityVO> pageMyActivities(ActivityQueryDTO query);

    /**
     * 社长端活动详情：可查看本社团任意状态的活动
     */
    ActivityVO getMyActivityDetail(Long activityId);

    /**
     * 社长发布活动
     *
     * @param dto submit=true 直接进入待审核，false 保存为草稿
     * @return 新活动ID
     */
    Long createActivity(ActivitySaveDTO dto);

    /**
     * 社长编辑活动（仅草稿 / 已驳回 / 已下架可编辑）
     */
    void updateActivity(Long activityId, ActivitySaveDTO dto);

    /**
     * 提交审核：草稿 / 已驳回 / 已下架 -> 待审核
     */
    void submitAudit(Long activityId);

    /**
     * 下架活动：已发布 / 进行中 -> 已下架
     */
    void offlineActivity(Long activityId);

    /**
     * 删除活动（仅草稿 / 已驳回，逻辑删除）
     */
    void deleteActivity(Long activityId);

    /**
     * 管理员端活动列表：全部社团、全部状态
     */
    PageResult<ActivityVO> pageAdminActivities(ActivityQueryDTO query);

    /**
     * 管理员审核活动：待审核 -> 已发布 / 已驳回
     */
    void auditActivity(Long activityId, AuditDTO dto);

    /**
     * 按时间自动流转活动状态：已发布(2) -> 进行中(3) -> 已结束(4)
     *
     * @return 本次流转的活动数量
     */
    int refreshTimeBasedStatus();
}
