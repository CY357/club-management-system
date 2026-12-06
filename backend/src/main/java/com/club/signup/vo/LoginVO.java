package com.club.signup.vo;

import com.club.signup.common.RoleConstants;
import com.club.signup.entity.SysUser;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录成功返回结果
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** JWT 令牌 */
    private String token;

    /** 令牌类型，前端拼接为 Authorization: Bearer {token} */
    private String tokenType;

    /** 有效期（毫秒） */
    private Long expiresIn;

    private Long userId;

    private String username;

    private String realName;

    /** 角色编码：STUDENT / PRESIDENT / ADMIN */
    private String role;

    /** 角色中文名 */
    private String roleName;

    private String avatar;

    /** 所属社团（社长专用，其他角色为空） */
    private Long clubId;

    public static LoginVO of(SysUser user, String token, long expiresIn) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setTokenType("Bearer");
        vo.setExpiresIn(expiresIn);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleConstants.displayName(user.getRole()));
        vo.setAvatar(user.getAvatar());
        vo.setClubId(user.getClubId());
        return vo;
    }
}
