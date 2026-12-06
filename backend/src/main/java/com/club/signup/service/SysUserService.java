package com.club.signup.service;

import com.club.signup.entity.SysUser;

/**
 * 用户业务接口
 */
public interface SysUserService {

    /**
     * 按账号查询用户
     */
    SysUser getByUsername(String username);

    /**
     * 按主键查询用户
     */
    SysUser getById(Long id);
}
