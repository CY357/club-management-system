package com.club.signup.security;

import com.club.signup.common.BusinessException;
import com.club.signup.common.ResultCode;
import com.club.signup.entity.SysUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具类
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录主体，未登录时抛出业务异常
     */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return (LoginUser) authentication.getPrincipal();
    }

    /**
     * 当前登录用户信息
     */
    public static SysUser getUser() {
        return getLoginUser().getUser();
    }

    /**
     * 当前登录用户ID
     */
    public static Long getUserId() {
        return getLoginUser().getUserId();
    }

    /**
     * 当前登录用户角色：STUDENT / PRESIDENT / ADMIN
     */
    public static String getRole() {
        return getLoginUser().getRole();
    }

    /**
     * 是否拥有指定角色
     */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getAuthorities() != null
                && authentication.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + role).equals(a.getAuthority()));
    }
}
