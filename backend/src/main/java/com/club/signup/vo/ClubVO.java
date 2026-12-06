package com.club.signup.vo;

import com.club.signup.common.ClubStatus;
import com.club.signup.entity.Club;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社团出参（列表 / 详情 / 审核列表共用）
 */
@Data
public class ClubVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String logo;

    private String category;

    private String intro;

    private Long presidentId;

    private String presidentName;

    /** 申请人账号（管理员审核时展示，关联 sys_user.username） */
    private String presidentUsername;

    private Integer memberCount;

    /** 0待审核 1已通过 2已驳回 */
    private Integer status;

    private String rejectReason;

    private LocalDateTime createTime;

    public String getStatusText() {
        return ClubStatus.displayName(status);
    }

    public static ClubVO of(Club club) {
        ClubVO vo = new ClubVO();
        vo.setId(club.getId());
        vo.setName(club.getName());
        vo.setLogo(club.getLogo());
        vo.setCategory(club.getCategory());
        vo.setIntro(club.getIntro());
        vo.setPresidentId(club.getPresidentId());
        vo.setPresidentName(club.getPresidentName());
        vo.setMemberCount(club.getMemberCount());
        vo.setStatus(club.getStatus());
        vo.setRejectReason(club.getRejectReason());
        vo.setCreateTime(club.getCreateTime());
        return vo;
    }
}
