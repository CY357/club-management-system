package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.dto.ClubUpdateDTO;
import com.club.signup.service.ClubService;
import com.club.signup.vo.ClubVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 社团负责人端：社团信息维护（仅 PRESIDENT）
 * <p>
 * GET /api/president/club   查看本社团信息
 * PUT /api/president/club   修改本社团信息
 */
@RestController
@RequestMapping("/api/president/club")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRESIDENT')")
public class PresidentClubController {

    private final ClubService clubService;

    @GetMapping
    public Result<ClubVO> myClub() {
        return Result.success(clubService.getMyClub());
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody ClubUpdateDTO dto) {
        clubService.updateMyClub(dto);
        return Result.success("社团信息已更新", null);
    }
}
