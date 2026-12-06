package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.common.RoleConstants;
import com.club.signup.entity.SysUser;
import com.club.signup.security.SecurityUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 系统自检接口（用于验证鉴权链路是否生效）
 * <p>
 * GET /api/system/ping          登录即可访问
 * GET /api/system/admin/ping    仅管理员可访问（学生访问返回 403）
 * GET /api/system/president/ping 仅社长可访问
 * <p>
 * 说明：本控制器仅用于第一阶段验证 401/403 与角色隔离，
 * 后续业务模块开发完成后可保留作为健康检查接口。
 */
@RestController
@RequestMapping("/api/system")
public class SystemController {

    @GetMapping("/ping")
    public Result<Map<String, Object>> ping() {
        SysUser user = SecurityUtils.getUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("message", "鉴权链路正常");
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        data.put("roleName", RoleConstants.displayName(user.getRole()));
        data.put("serverTime", LocalDateTime.now());
        return Result.success(data);
    }

    @GetMapping("/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> adminPing() {
        return Result.success("管理员权限校验通过");
    }

    @GetMapping("/president/ping")
    @PreAuthorize("hasRole('PRESIDENT')")
    public Result<String> presidentPing() {
        return Result.success("社团负责人权限校验通过");
    }
}
