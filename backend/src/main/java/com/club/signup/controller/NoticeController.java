package com.club.signup.controller;

import com.club.signup.common.PageResult;
import com.club.signup.common.Result;
import com.club.signup.dto.NoticeQueryDTO;
import com.club.signup.service.NoticeService;
import com.club.signup.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公告（登录用户）
 * <p>
 * GET /api/notices  当前用户可见的已发布公告，按发布时间倒序
 * <p>
 * 可见性：ALL 公告所有人可见；STUDENT / PRESIDENT 范围公告只对对应角色可见；管理员可见全部。
 */
@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping
    public Result<PageResult<NoticeVO>> page(NoticeQueryDTO query) {
        return Result.success(noticeService.pageVisibleNotices(query));
    }
}
