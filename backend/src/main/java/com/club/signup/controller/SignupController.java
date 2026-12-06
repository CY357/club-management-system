package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.common.SignupStatus;
import com.club.signup.dto.CheckinDTO;
import com.club.signup.dto.SignupDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.service.CheckinService;
import com.club.signup.service.SignupService;
import com.club.signup.vo.CheckinResultVO;
import com.club.signup.vo.SignupResultVO;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 报名 / 签到接口（学生端，学生与社长都具备报名、签到能力）
 * <p>
 * POST   /api/signups                       报名活动
 * POST   /api/signups/checkin               活动签到（需在社长设置的签到时间窗内）
 * DELETE /api/signups/{id}                  取消报名
 * GET    /api/signups/my                    我的报名分页
 * GET    /api/signups/my/activity/{id}      我在某个活动下的报名 / 签到记录
 */
@RestController
@RequestMapping("/api/signups")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STUDENT','PRESIDENT')")
public class SignupController {

    private final SignupService signupService;
    private final CheckinService checkinService;

    @PostMapping
    public Result<SignupResultVO> signup(@Valid @RequestBody SignupDTO dto) {
        SignupResultVO result = signupService.signup(dto);
        String message = result.getStatus() != null && result.getStatus() == SignupStatus.PENDING
                ? "报名已提交，等待社团负责人审核"
                : "报名成功";
        return Result.success(message, result);
    }

    /**
     * 活动签到：同一用户同一活动只能签到一次，重复提交会返回「您已签到，请勿重复签到」
     */
    @PostMapping("/checkin")
    public Result<CheckinResultVO> checkin(@Valid @RequestBody CheckinDTO dto) {
        return Result.success("签到成功", checkinService.checkin(dto));
    }

    @DeleteMapping("/{id:\\d+}")
    public Result<Void> cancel(@PathVariable Long id) {
        signupService.cancel(id);
        return Result.success("已取消报名", null);
    }

    @GetMapping("/my")
    public Result<PageResult<SignupVO>> pageMy(SignupQueryDTO query) {
        return Result.success(signupService.pageMySignups(query));
    }

    @GetMapping("/my/activity/{activityId:\\d+}")
    public Result<SignupVO> mySignup(@PathVariable Long activityId) {
        return Result.success(signupService.getMySignup(activityId));
    }
}
