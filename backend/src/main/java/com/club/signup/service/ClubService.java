package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.AuditDTO;
import com.club.signup.dto.ClubApplyDTO;
import com.club.signup.dto.ClubQueryDTO;
import com.club.signup.dto.ClubUpdateDTO;
import com.club.signup.vo.ClubVO;

/**
 * 社团业务接口
 */
public interface ClubService {

    /**
     * 学生端社团列表：仅返回已通过审核的社团
     */
    PageResult<ClubVO> pageApprovedClubs(ClubQueryDTO query);

    /**
     * 学生端社团详情：仅已通过审核的社团可查看
     */
    ClubVO getApprovedClub(Long clubId);

    /**
     * 当前登录人所属社团（社长）或最近一次申请（学生），无则返回 null
     */
    ClubVO getMyClub();

    /**
     * 学生提交社团创建申请，状态为待审核
     */
    void apply(ClubApplyDTO dto);

    /**
     * 社团负责人修改自己社团的基本信息
     */
    void updateMyClub(ClubUpdateDTO dto);

    /**
     * 管理员端社团列表：可按状态筛选（含待审核、已驳回）
     */
    PageResult<ClubVO> pageAllClubs(ClubQueryDTO query);

    /**
     * 管理员审核社团创建申请
     * <p>
     * 通过：社团转为已通过，申请人升级为社团负责人并绑定该社团；
     * 驳回：记录驳回原因，申请人仍为学生。
     */
    void audit(Long clubId, AuditDTO dto);
}
