package com.club.signup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.club.signup.dto.UserQueryDTO;
import com.club.signup.entity.SysUser;
import com.club.signup.vo.AdminUserVO;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表持久层
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 按登录账号查询用户（SQL 见 resources/mapper/SysUserMapper.xml）
     *
     * @param username 登录账号
     * @return 用户信息，不存在返回 null
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 按学号查询用户
     *
     * @param studentNo 学号
     * @return 用户信息，不存在返回 null
     */
    SysUser selectByStudentNo(@Param("studentNo") String studentNo);

    /**
     * 管理员端用户分页查询（关联 club 表带出社团名称）
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    IPage<AdminUserVO> selectUserPage(IPage<AdminUserVO> page, @Param("query") UserQueryDTO query);
}
