package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.AssignPresidentDTO;
import com.club.signup.dto.UserQueryDTO;
import com.club.signup.service.AdminUserService;
import com.club.signup.vo.AdminUserVO;
import com.club.signup.vo.ClubOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理员端用户管理接口（仅 ADMIN 角色可访问）
 * <p>
 * GET    /api/admin/users                    用户分页查询
 * GET    /api/admin/users/{id}               用户详情
 * PUT    /api/admin/users/{id}/status        启用 / 禁用账号
 * PUT    /api/admin/users/{id}/president     分配社团负责人身份并绑定社团
 * DELETE /api/admin/users/{id}/president     撤销社团负责人身份
 * GET    /api/admin/users/club-options       社团下拉选项（已通过审核）
 * <p>
 * 权限双保险：此处 @PreAuthorize + SecurityConfig 中 /api/admin/** 的 URL 级拦截。
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public Result<PageResult<AdminUserVO>> page(UserQueryDTO query) {
        return Result.success(adminUserService.pageUsers(query));
    }

    /**
     * 路径变量限定为数字，避免与 /club-options 冲突
     */
    @GetMapping("/{id:\\d+}")
    public Result<AdminUserVO> detail(@PathVariable Long id) {
        return Result.success(adminUserService.getUserDetail(id));
    }

    @PutMapping("/{id:\\d+}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminUserService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id:\\d+}/president")
    public Result<Void> assignPresident(@PathVariable Long id, @Valid @RequestBody AssignPresidentDTO dto) {
        adminUserService.assignPresident(id, dto.getClubId());
        return Result.success();
    }

    @DeleteMapping("/{id:\\d+}/president")
    public Result<Void> revokePresident(@PathVariable Long id) {
        adminUserService.revokePresident(id);
        return Result.success();
    }

    @GetMapping("/club-options")
    public Result<List<ClubOptionVO>> clubOptions() {
        return Result.success(adminUserService.listClubOptions());
    }
}
