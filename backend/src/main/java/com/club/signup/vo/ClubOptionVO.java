package com.club.signup.vo;

import com.club.signup.entity.Club;
import lombok.Data;

import java.io.Serializable;

/**
 * 社团下拉选项（管理员分配负责人时选择社团使用）
 */
@Data
public class ClubOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String category;

    /** 当前负责人ID，为空表示暂未绑定 */
    private Long presidentId;

    /** 当前负责人姓名 */
    private String presidentName;

    public static ClubOptionVO of(Club club) {
        ClubOptionVO vo = new ClubOptionVO();
        vo.setId(club.getId());
        vo.setName(club.getName());
        vo.setCategory(club.getCategory());
        vo.setPresidentId(club.getPresidentId());
        vo.setPresidentName(club.getPresidentName());
        return vo;
    }
}
