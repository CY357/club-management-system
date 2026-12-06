package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.SignupAuditDTO;
import com.club.signup.dto.SignupQueryDTO;
import com.club.signup.service.SignupService;
import com.club.signup.util.ExcelExportUtil;
import com.club.signup.vo.SignupVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 报名名单接口（社团负责人，仅 PRESIDENT）
 * <p>
 * GET /api/president/signups          本社团全部活动的报名记录（可按 activityId / status / keyword 筛选）
 * PUT /api/president/signups/audit    批量通过 / 拒绝报名申请
 * GET /api/president/signups/export   导出报名名单 Excel（仅本社团活动）
 * <p>
 * 权限说明：URL 级（SecurityConfig 中 /api/president/** 要求 PRESIDENT）
 * + 方法级（@PreAuthorize）+ 数据级（Service 校验活动归属本社团）三重控制。
 */
@RestController
@RequestMapping("/api/president/signups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRESIDENT')")
public class PresidentSignupController {

    /** 报名时间列格式，与接口 JSON 返回保持一致 */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 导出文件名中的时间戳 */
    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /** 导出列：姓名、学号、联系方式、报名时间、审核状态 */
    private static final String[] EXPORT_HEADERS = {"姓名", "学号", "联系方式", "报名时间", "审核状态"};

    private final SignupService signupService;

    @GetMapping
    public Result<PageResult<SignupVO>> page(SignupQueryDTO query) {
        return Result.success(signupService.pageClubSignups(query));
    }

    /**
     * 批量审核报名：通过后学生获得参加资格，拒绝时名额自动归还活动
     */
    @PutMapping("/audit")
    public Result<Integer> audit(@Valid @RequestBody SignupAuditDTO dto) {
        int count = signupService.auditSignups(dto);
        String message = Boolean.TRUE.equals(dto.getApproved())
                ? "已通过 " + count + " 条报名"
                : "已拒绝 " + count + " 条报名，名额已归还";
        return Result.success(message, count);
    }

    /**
     * 导出报名名单（xlsx）。
     * <p>
     * 直接向响应流写出文件，不包装成统一 JSON；文件名通过 Content-Disposition 返回，
     * 前端用 blob 方式接收即可触发下载。
     *
     * @param query    activityId 必填，status 可选（按审核状态筛选导出）
     * @param response HTTP 响应
     */
    @GetMapping("/export")
    public void export(SignupQueryDTO query, HttpServletResponse response) throws IOException {
        List<SignupVO> signups = signupService.listSignupsForExport(query);

        List<Object[]> rows = new ArrayList<>(signups.size());
        for (SignupVO signup : signups) {
            rows.add(new Object[]{
                    safe(signup.getRealName()),
                    safe(signup.getStudentNo()),
                    safe(signup.getPhone()),
                    signup.getCreateTime() == null ? "" : signup.getCreateTime().format(TIME_FORMATTER),
                    safe(signup.getStatusText())
            });
        }

        String fileName = "报名名单_" + LocalDateTime.now().format(FILE_TIME_FORMATTER);
        ExcelExportUtil.export(response, fileName, "报名名单", EXPORT_HEADERS, rows);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
