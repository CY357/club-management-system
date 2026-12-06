package com.club.signup.service;

import com.club.signup.common.PageResult;
import com.club.signup.dto.UserQueryDTO;
import com.club.signup.vo.AdminUserVO;
import com.club.signup.vo.ClubOptionVO;

import java.util.List;

/**
 * 管理员端用户管理业务接口
 * <p>
 * 包含：用户分页查询、查看详情、启用/禁用、分配社团负责人身份、撤销社长身份。
 */
public interface AdminUserService {

    /**
     * 分页查询用户（支持关键字、角色、状态、社团过滤）
     */
    PageResult<AdminUserVO> pageUsers(UserQueryDTO query);

    /**
     * 查看用户详情
     */
    AdminUserVO getUserDetail(Long userId);

    /**
     * 启用 / 禁用账号
     *
     * @param userId 目标用户ID
     * @param status 1正常 0禁用
     */
    void updateStatus(Long userId, Integer status);

    /**
     * 分配社团负责人身份并绑定社团
     * <p>
     * 校验：目标用户不能是管理员；社团必须存在且已通过审核；社团不能已被其他负责人绑定。
     * 同时回写 club.president_id / president_name，保证双向一致。
     */
    void assignPresident(Long userId, Long clubId);

    /**
     * 撤销社团负责人身份（降级为学生并解绑社团）
     */
    void revokePresident(Long userId);

    /**
     * 社团下拉选项（仅返回已通过审核的社团）
     */
    List<ClubOptionVO> listClubOptions();
}
