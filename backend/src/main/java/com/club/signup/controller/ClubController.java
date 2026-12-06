package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.ClubApplyDTO;
import com.club.signup.dto.ClubQueryDTO;
import com.club.signup.service.ClubService;
import com.club.signup.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 社团接口（学生端）
 * <p>
 * GET  /api/clubs           已通过审核的社团分页列表
 * GET  /api/clubs/my        我所属 / 最近申请的社团（含待审核进度）
 * GET  /api/clubs/{id}      社团详情
 * POST /api/clubs/apply     学生提交社团创建申请（仅 STUDENT）
 */
@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    @GetMapping
    public Result<PageResult<ClubVO>> page(ClubQueryDTO query) {
        return Result.success(clubService.pageApprovedClubs(query));
    }

    @GetMapping("/my")
    public Result<ClubVO> myClub() {
        return Result.success(clubService.getMyClub());
    }

    @GetMapping("/{id:\\d+}")
    public Result<ClubVO> detail(@PathVariable Long id) {
        return Result.success(clubService.getApprovedClub(id));
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public Result<Void> apply(@Valid @RequestBody ClubApplyDTO dto) {
        clubService.apply(dto);
        return Result.success("社团创建申请已提交，请等待管理员审核", null);
    }
}
