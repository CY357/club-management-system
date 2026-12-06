package com.club.signup.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 活动列表查询参数
 */
@Data
public class ActivityQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 关键字：活动标题 / 活动地点 */
    private String keyword;

    /** 所属社团 */
    private Long clubId;

    /** 活动状态，为空表示不限制（学生端默认只看报名中） */
    private Integer status;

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
