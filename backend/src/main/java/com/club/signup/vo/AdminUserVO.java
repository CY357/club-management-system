package com.club.signup.vo;

import com.club.signup.common.RoleConstants;
import com.club.signup.entity.SysUser;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 管理员端用户列表 / 详情出参
 * <p>
 * 不含密码字段；俱乐部名称来自 club 表关联查询。
 * genderText / roleName / statusText 为计算属性，由 getter 提供，无需数据库映射。
 */
@Data
public class AdminUserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String realName;

    private String studentNo;

    /** 性别：0未知 1男 2女 */
    private Integer gender;

    private String phone;

    private String email;

    private String college;

    private String major;

    private String className;

    private String avatar;

    /** 角色：STUDENT / PRESIDENT / ADMIN */
    private String role;

    /** 所属社团ID */
    private Long clubId;

    /** 所属社团名称（关联 club.name） */
    private String clubName;

    /** 状态：1正常 0禁用 */
    private Integer status;

    private LocalDateTime createTime;

    public String getGenderText() {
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

    public String getRoleName() {
        return RoleConstants.displayName(role);
    }

    public String getStatusText() {
        return status != null && status == 1 ? "正常" : "已禁用";
    }

    /**
     * 由实体转换（单条详情场景）
     */
    public static AdminUserVO of(SysUser user, String clubName) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setStudentNo(user.getStudentNo());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setCollege(user.getCollege());
        vo.setMajor(user.getMajor());
        vo.setClassName(user.getClassName());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setClubId(user.getClubId());
        vo.setClubName(clubName);
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
