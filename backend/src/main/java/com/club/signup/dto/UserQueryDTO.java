package com.club.signup.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户列表查询参数（管理员端）
 */
@Data
public class UserQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;

    /** 关键字：账号 / 姓名 / 学号 模糊匹配 */
    private String keyword;

    /** 角色：STUDENT / PRESIDENT / ADMIN，为空表示全部 */
    private String role;

    /** 状态：1正常 0禁用，为空表示全部 */
    private Integer status;

    /** 所属社团ID，为空表示全部 */
    private Long clubId;

    public Integer getPageNum() {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    public Integer getPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        // 防止一次查询过多数据拖垮数据库
        return pageSize > 100 ? 100 : pageSize;
    }
}
