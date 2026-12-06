package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.AuditDTO;
import com.club.signup.dto.ClubQueryDTO;
import com.club.signup.service.ClubService;
import com.club.signup.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 管理员端：社团审核（仅 ADMIN）
 * <p>
 * GET /api/admin/clubs              全部社团分页（可按状态筛选待审核）
 * PUT /api/admin/clubs/{id}/audit   审核社团创建申请
 */
@RestController
@RequestMapping("/api/admin/clubs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminClubController {

    private final ClubService clubService;

    @GetMapping
    public Result<PageResult<ClubVO>> page(ClubQueryDTO query) {
        return Result.success(clubService.pageAllClubs(query));
    }

    @PutMapping("/{id:\\d+}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        clubService.audit(id, dto);
        return Result.success(Boolean.TRUE.equals(dto.getApproved()) ? "社团已通过审核" : "社团申请已驳回", null);
    }
}
