package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.NoticeDTO;
import com.club.signup.dto.NoticeQueryDTO;
import com.club.signup.vo.NoticeVO;

/**
 * 系统公告业务接口
 */
public interface NoticeService {

    /**
     * 管理员：公告分页（含已下线）
     */
    PageResult<NoticeVO> pageNotices(NoticeQueryDTO query);

    /**
     * 当前登录用户：可见公告分页（仅已发布，且可见范围匹配当前角色）
     */
    PageResult<NoticeVO> pageVisibleNotices(NoticeQueryDTO query);

    /**
     * 发布公告
     *
     * @return 新公告ID
     */
    Long createNotice(NoticeDTO dto);

    /**
     * 编辑公告
     */
    void updateNotice(Long id, NoticeDTO dto);

    /**
     * 上线 / 下线
     *
     * @param status 1 发布 0 下线
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除（逻辑删除）
     */
    void deleteNotice(Long id);
}
