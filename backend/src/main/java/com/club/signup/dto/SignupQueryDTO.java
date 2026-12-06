package com.club.signup.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 报名记录查询参数（学生端 / 社长端 / 管理员端共用）
 * <p>
 * userId、clubId 属于「服务端强制条件」，由 Service 按当前登录人注入，
 * 即使前端伪造这两个参数也不会生效：
 * - 学生端：强制 userId = 当前登录人
 * - 社长端：强制 clubId = 本人社团
 * - 管理员端：不做强制限制
 */
@Data
public class SignupQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 关键字：活动标题 / 报名人姓名 / 账号 / 学号 */
    private String keyword;

    /** 报名状态筛选：0待审核 1已通过 2已取消 3已签到，为空表示全部 */
    private Integer status;

    /** 活动ID，为空表示全部 */
    private Long activityId;

    /** 社团ID（服务端注入 / 管理员可筛选用） */
    private Long clubId;

    /** 报名人ID（服务端强制注入，不接受前端传值） */
    private Long userId;

    public Integer getPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public Integer getPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return pageSize > 100 ? 100 : pageSize;
    }
}
