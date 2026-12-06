package com.club.signup.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 公告分页查询条件
 */
@Data
public class NoticeQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 标题 / 内容关键字 */
    private String keyword;

    /** 状态：1 发布 0 下线 */
    private Integer status;

    /** 可见范围：ALL / STUDENT / PRESIDENT */
    private String targetRole;
}
