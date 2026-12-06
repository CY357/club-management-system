package com.club.signup.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社团活动实体
 * <p>
 * 名额控制说明（下阶段报名模块实现）：
 * currentParticipants 记录已报名人数，报名时通过条件更新
 * UPDATE club_activity SET current_participants = current_participants + 1
 * WHERE id = ? AND (max_participants = 0 OR current_participants &lt; max_participants)
 * 的受影响行数判断是否抢到名额，从而在数据库层面杜绝超报。
 */
@Data
@TableName("club_activity")
public class ClubActivity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属社团ID */
    private Long clubId;

    /** 活动标题 */
    private String title;

    private String cover;

    /** 活动详情 */
    private String content;

    /** 活动地点 */
    private String location;

    /** 活动开始时间 */
    private LocalDateTime startTime;

    /** 活动结束时间 */
    private LocalDateTime endTime;

    /** 报名开始时间 */
    private LocalDateTime signupStartTime;

    /** 报名截止时间 */
    private LocalDateTime signupEndTime;

    /** 报名人数上限，0 表示不限 */
    private Integer maxParticipants;

    /** 当前已报名人数 */
    private Integer currentParticipants;

    /** 报名是否需要审核：0否 1是 */
    private Integer needAudit;

    /** 签到开始时间（为空表示未开启签到） */
    private LocalDateTime checkinStartTime;

    /** 签到截止时间（为空表示未开启签到） */
    private LocalDateTime checkinEndTime;

    /** 状态：0草稿 1待审核 2已发布(报名中) 3进行中 4已结束 5已下架 6已驳回 */
    private Integer status;

    private String rejectReason;

    /** 创建人用户ID */
    private Long creatorId;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
