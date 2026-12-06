package com.club.signup.controller;

import com.club.signup.common.Result;
import com.club.signup.dto.LoginDTO;
import com.club.signup.dto.RegisterDTO;
import com.club.signup.dto.UpdatePasswordDTO;
import com.club.signup.dto.UpdateProfileDTO;
import com.club.signup.service.AuthService;
import com.club.signup.vo.LoginVO;
import com.club.signup.vo.UserProfileVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 认证接口
 * <p>
 * POST /api/auth/login     登录（白名单，无需 Token）
 * POST /api/auth/register  学生注册（白名单，无需 Token）
 * POST /api/auth/logout    退出登录
 * GET  /api/auth/me        获取当前登录用户资料
 * PUT  /api/auth/profile   修改当前登录用户资料
 * PUT  /api/auth/password  修改密码
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(authService.login(loginDTO));
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserProfileVO> currentUser() {
        return Result.success(authService.getCurrentUser());
    }

    @PutMapping("/profile")
    public Result<UserProfileVO> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        return Result.success("资料修改成功", authService.updateProfile(dto));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        authService.updatePassword(dto);
        return Result.success();
    }
}
