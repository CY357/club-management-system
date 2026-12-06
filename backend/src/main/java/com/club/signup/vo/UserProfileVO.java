package com.club.signup.vo;

import com.club.signup.common.RoleConstants;
import com.club.signup.entity.SysUser;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 当前登录用户资料（不含密码等敏感字段）
 */
@Data
public class UserProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String realName;

    private String studentNo;

    /** 性别：0未知 1男 2女 */
    private Integer gender;

    private String genderText;

    private String phone;

    private String email;

    private String college;

    private String major;

    private String className;

    private String avatar;

    private String role;

    private String roleName;

    private Long clubId;

    private LocalDateTime createTime;

    public static UserProfileVO of(SysUser user) {
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setStudentNo(user.getStudentNo());
        vo.setGender(user.getGender());
        vo.setGenderText(genderText(user.getGender()));
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setCollege(user.getCollege());
        vo.setMajor(user.getMajor());
        vo.setClassName(user.getClassName());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleConstants.displayName(user.getRole()));
        vo.setClubId(user.getClubId());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    private static String genderText(Integer gender) {
        if (gender == null) {
            return "未设置";
        }
        switch (gender) {
            case 1:
                return "男";
            case 2:
                return "女";
            default:
                return "未设置";
        }
    }
}
