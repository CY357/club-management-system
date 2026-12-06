package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.SignupAuditDTO;
import com.club.signup.dto.SignupDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.vo.SignupResultVO;
import com.club.signup.vo.SignupVO;

import java.util.List;

/**
 * 活动报名业务接口
 * <p>
 * 报名 / 取消报名均涉及「活动名额计数 + 报名记录」两张表，
 * 必须在同一事务内完成，任何一步失败都要整体回滚。
 */
public interface SignupService {

    /**
     * 学生报名活动
     * <p>
     * 校验顺序：报名时间窗 -> 活动状态 -> 名额 -> 是否已报名，
     * 然后原子扣减名额 + 写入报名记录（失败整体回滚）。
     *
     * @param dto 活动ID + 报名备注
     * @return 报名结果（含记录ID与初始状态）
     */
    SignupResultVO signup(SignupDTO dto);

    /**
     * 取消报名：回补活动名额，并把报名记录状态置为「已取消」
     *
     * @param signupId 报名记录ID
     */
    void cancel(Long signupId);

    /**
     * 学生查看自己的报名记录
     */
    PageResult<SignupVO> pageMySignups(SignupQueryDTO query);

    /**
     * 学生查看自己在某个活动下的报名记录（活动详情页展示用）
     *
     * @return 未报名返回 null
     */
    SignupVO getMySignup(Long activityId);

    /**
     * 社长查看本社团活动的报名记录
     */
    PageResult<SignupVO> pageClubSignups(SignupQueryDTO query);

    /**
     * 管理员查看全校报名记录
     */
    PageResult<SignupVO> pageAllSignups(SignupQueryDTO query);

    /**
     * 社长批量审核报名（全部成功或全部回滚）
     * <p>
     * 通过：待审核 -> 已通过，名额不变；
     * 拒绝：待审核 -> 已驳回，并把该报名占用的名额归还活动。
     *
     * @param dto 报名记录ID集合 + 审核结果 + 审核意见
     * @return 实际审核通过的记录数
     */
    int auditSignups(SignupAuditDTO dto);

    /**
     * 查询导出用的报名明细（不分页，供 Controller 写入 Excel）
     * <p>
     * 权限：必须是活动所属社团的负责人；行数超过上限时拒绝导出。
     *
     * @param query 必须指定 activityId，status 可选
     * @return 报名明细，按报名先后升序
     */
    List<SignupVO> listSignupsForExport(SignupQueryDTO query);
}
