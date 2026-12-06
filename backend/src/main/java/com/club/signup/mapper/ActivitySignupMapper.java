package com.club.signup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.entity.ActivitySignup;
import com.club.signup.vo.CheckinStatsVO;
import com.club.signup.vo.SignupVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动报名表持久层
 * <p>
 * 并发相关的写操作全部使用「条件 UPDATE」，由数据库行锁保证原子性，
 * 不使用「先查再改」的写法，避免并发下的丢失更新。
 */
public interface ActivitySignupMapper extends BaseMapper<ActivitySignup> {

    /**
     * 报名记录分页（学生 / 社长 / 管理员共用，条件由 Service 注入）
     *
     * @param page  分页对象
     * @param query 查询条件，userId / clubId 为服务端强制条件
     * @return 分页结果
     */
    IPage<SignupVO> selectSignupPage(IPage<SignupVO> page, @Param("query") SignupQueryDTO query);

    /**
     * 查询某活动下某人的报名记录（用于活动详情页展示「我的报名」状态）
     *
     * @return 不存在返回 null
     */
    SignupVO selectSignupByActivityAndUser(@Param("activityId") Long activityId,
                                           @Param("userId") Long userId);

    /**
     * 重新激活「已取消」的报名记录（取消后再次报名时复用原记录）
     * <p>
     * 条件 status = 2 是并发控制点：同一用户的并发重复提交只有一次能把记录
     * 从「已取消」改回有效状态，其余请求受影响行数为 0，由 Service 转成重复报名提示。
     *
     * @param id          报名记录ID
     * @param status      目标状态：0待审核 / 1已通过
     * @param applyRemark 报名备注
     * @return 受影响行数
     */
    int reactivate(@Param("id") Long id,
                   @Param("status") Integer status,
                   @Param("applyRemark") String applyRemark);

    /**
     * 取消报名：仅「待审核(0) / 已通过(1)」可取消
     * <p>
     * status IN (0,1) 是并发控制点：并发重复取消时只有一个事务受影响行数为 1，
     * 其余为 0，Service 据此抛异常回滚已回补的名额，保证状态与计数一致。
     *
     * @return 受影响行数
     */
    int cancel(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 按查询条件统计报名记录数（导出行数上限校验用，避免一次性加载过多数据）
     */
    Long countSignups(@Param("query") SignupQueryDTO query);

    /**
     * 按查询条件查询全部报名记录（不分页，仅供导出使用）
     * <p>
     * 调用前必须由 Service 完成社团归属校验与行数上限校验。
     *
     * @return 报名记录列表，按报名ID升序（导出文件按报名先后排列）
     */
    List<SignupVO> selectSignupList(@Param("query") SignupQueryDTO query);

    /**
     * 批量审核报名：仅把「待审核(0)」的记录改为目标状态
     * <p>
     * 条件 status = 0 是并发控制点：如果某条记录在审核过程中被学生取消，
     * 受影响行数会小于传入条数，Service 据此抛异常整批回滚，
     * 不会出现「部分记录已审核、部分未审核」的中间状态。
     *
     * @param ids        报名记录ID集合
     * @param status     目标状态：1已通过 / 4已驳回
     * @param auditRemark 审核意见
     * @param auditTime  审核时间
     * @return 实际更新行数
     */
    int auditBatch(@Param("ids") List<Long> ids,
                   @Param("status") Integer status,
                   @Param("auditRemark") String auditRemark,
                   @Param("auditTime") LocalDateTime auditTime);

    /**
     * 签到：把「已通过(1)」的报名记录改为「已签到(3)」并记录签到时间
     * <p>
     * 条件 status = 1 是并发控制点：
     * 同一用户并发点击签到，只有第一个事务能把 1 改成 3，
     * 其余请求受影响行数为 0，Service 据此返回「请勿重复签到」。
     *
     * @param activityId 活动ID
     * @param userId     签到用户ID
     * @param signTime   签到时间
     * @return 受影响行数：1 签到成功，0 已签到 / 未通过审核 / 未报名
     */
    int checkin(@Param("activityId") Long activityId,
                @Param("userId") Long userId,
                @Param("signTime") LocalDateTime signTime);

    /**
     * 活动签到名单分页（仅应到名单：已通过 + 已签到，未签到排前面方便现场点名）
     */
    IPage<SignupVO> selectCheckinPage(IPage<SignupVO> page, @Param("query") SignupQueryDTO query);

    /**
     * 活动签到统计：统计口径见 {@link CheckinStatsVO}
     *
     * @param activityId 活动ID
     * @return 原始计数，活动不存在时返回 null
     */
    CheckinStatsVO selectCheckinStats(@Param("activityId") Long activityId);
}
