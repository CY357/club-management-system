package com.club.signup.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动发布 / 编辑参数
 * <p>
 * 时间字段由前端传 "yyyy-MM-dd HH:mm:ss"，服务端统一校验：
 * 报名开始 &lt; 报名截止 &lt;= 活动开始 &lt; 活动结束。
 */
@Data
public class ActivitySaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入活动标题")
    @Size(max = 120, message = "活动标题不能超过 120 个字符")
    private String title;

    @Size(max = 255, message = "封面地址过长")
    private String cover;

    @NotBlank(message = "请填写活动详情")
    @Size(max = 5000, message = "活动详情不能超过 5000 个字符")
    private String content;

    @NotBlank(message = "请填写活动地点")
    @Size(max = 150, message = "活动地点不能超过 150 个字符")
    private String location;

    /** 活动开始时间 */
    @NotNull(message = "请选择活动开始时间")
    private LocalDateTime startTime;

    /** 活动结束时间 */
    @NotNull(message = "请选择活动结束时间")
    private LocalDateTime endTime;

    /** 报名开始时间 */
    @NotNull(message = "请选择报名开始时间")
    private LocalDateTime signupStartTime;

    /** 报名截止时间 */
    @NotNull(message = "请选择报名截止时间")
    private LocalDateTime signupEndTime;

    /** 报名人数上限，0 表示不限 */
    @NotNull(message = "请设置报名人数上限")
    @Min(value = 0, message = "报名人数上限不能为负数")
    @Max(value = 10000, message = "报名人数上限不能超过 10000")
    private Integer maxParticipants;

    /** 报名是否需要审核：0否 1是 */
    @Min(value = 0, message = "审核标识不合法")
    @Max(value = 1, message = "审核标识不合法")
    private Integer needAudit;

    /** 是否直接提交审核：true 则创建后进入待审核，false 存为草稿 */
    private Boolean submit;
}
