package com.club.signup.vo;

import com.club.signup.entity.Notice;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公告出参
 */
@Data
public class NoticeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String content;

    private String publisherName;

    /** ALL / STUDENT / PRESIDENT */
    private String targetRole;

    /** 1 发布 0 下线 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public String getTargetRoleText() {
        if ("STUDENT".equals(targetRole)) {
            return "仅学生";
        }
        if ("PRESIDENT".equals(targetRole)) {
            return "仅社团负责人";
        }
        return "全体成员";
    }

    public String getStatusText() {
        return status != null && status == 1 ? "已发布" : "已下线";
    }

    public static NoticeVO of(Notice notice) {
        NoticeVO vo = new NoticeVO();
        vo.setId(notice.getId());
        vo.setTitle(notice.getTitle());
        vo.setContent(notice.getContent());
        vo.setPublisherName(notice.getPublisherName());
        vo.setTargetRole(notice.getTargetRole() == null ? "ALL" : notice.getTargetRole());
        vo.setStatus(notice.getStatus());
        vo.setCreateTime(notice.getCreateTime());
        vo.setUpdateTime(notice.getUpdateTime());
        return vo;
    }
}
