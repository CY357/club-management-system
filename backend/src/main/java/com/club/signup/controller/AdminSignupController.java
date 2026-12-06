package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.service.SignupService;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 报名记录接口（管理员，仅 ADMIN）
 * <p>
 * GET /api/admin/signups   全校报名记录分页
 * <p>
 * 支持按社团、活动、状态、关键字（活动标题 / 报名人姓名 / 账号 / 学号）筛选。
 */
@RestController
@RequestMapping("/api/admin/signups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminSignupController {

    private final SignupService signupService;

    @GetMapping
    public Result<PageResult<SignupVO>> page(SignupQueryDTO query) {
        return Result.success(signupService.pageAllSignups(query));
    }
}
