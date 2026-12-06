package com.club.signup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.club.signup.dto.ActivityQueryDTO;
import com.club.signup.entity.ClubActivity;
import com.club.signup.vo.ActivityVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 活动表持久层
 */
public interface ClubActivityMapper extends BaseMapper<ClubActivity> {

    /**
     * 活动分页查询（关联 club 带出社团名称）
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    IPage<ActivityVO> selectActivityPage(IPage<ActivityVO> page, @Param("query") ActivityQueryDTO query);

    /**
     * 活动详情
     *
     * @param id 活动ID
     * @return 活动视图，不存在返回 null
     */
    ActivityVO selectActivityDetail(@Param("id") Long id);

    /**
     * 状态流转：已发布(2) -> 进行中(3)，活动开始时间已到
     *
     * @return 受影响行数
     */
    @Update("UPDATE club_activity SET status = 3, update_time = NOW() " +
            "WHERE deleted = 0 AND status = 2 AND start_time IS NOT NULL AND start_time <= NOW()")
    int moveToOngoing();

    /**
     * 状态流转：进行中(3) -> 已结束(4)，活动结束时间已过
     *
     * @return 受影响行数
     */
    @Update("UPDATE club_activity SET status = 4, update_time = NOW() " +
            "WHERE deleted = 0 AND status = 3 AND end_time IS NOT NULL AND end_time <= NOW()")
    int moveToFinished();

    /**
     * 原子扣减报名名额（报名模块使用）
     * <p>
     * 依赖 InnoDB 行锁 + 条件更新：当且仅当仍有名额时才会更新成功，
     * 返回受影响行数为 1 表示抢名额成功，为 0 表示名额已满或活动状态已变更。
     * <p>
     * 「名额判断 + 自增」在同一条 SQL 内完成，不存在「先查后改」的竞态窗口，
     * 并发请求会被数据库行锁串行化，从而在数据库层面杜绝超报。
     * <p>
     * 额外附带 status = 2（报名中）条件：若管理员在报名瞬间下架活动，
     * 更新同样失败，Service 会回滚整个报名事务。
     *
     * @param activityId 活动ID
     * @return 受影响行数
     */
    @Update("UPDATE club_activity SET current_participants = current_participants + 1 " +
            "WHERE id = #{activityId} AND deleted = 0 AND status = 2 " +
            "AND (max_participants = 0 OR current_participants < max_participants)")
    int increaseParticipants(@Param("activityId") Long activityId);

    /**
     * 原子释放报名名额（取消报名使用，防止人数减为负数）
     *
     * @param activityId 活动ID
     * @return 受影响行数
     */
    @Update("UPDATE club_activity SET current_participants = current_participants - 1 " +
            "WHERE id = #{activityId} AND current_participants > 0")
    int decreaseParticipants(@Param("activityId") Long activityId);

    /**
     * 批量释放报名名额（社长批量拒绝报名时使用）
     * <p>
     * 一次 UPDATE 归还该活动下所有被拒绝记录占用的名额，减少加锁次数；
     * 条件 current_participants &gt;= #{count} 保证计数不会被减成负数，
     * 受影响行数为 0 说明计数与报名记录已不一致，由 Service 记录告警。
     *
     * @param activityId 活动ID
     * @param count      需要归还的名额数量
     * @return 受影响行数
     */
    @Update("UPDATE club_activity SET current_participants = current_participants - #{count} " +
            "WHERE id = #{activityId} AND deleted = 0 AND current_participants >= #{count}")
    int decreaseParticipantsBy(@Param("activityId") Long activityId, @Param("count") Integer count);
}
