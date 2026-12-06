package com.club.signup.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 社团列表查询参数
 */
@Data
public class ClubQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 关键字：社团名称 / 负责人姓名 */
    private String keyword;

    /** 社团类别 */
    private String category;

    /** 状态：0待审核 1已通过 2已驳回；为空表示全部（仅管理员端使用） */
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
