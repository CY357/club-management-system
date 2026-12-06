package com.club.signup.service;

import com.club.signup.dto.LoginDTO;
import com.club.signup.dto.RegisterDTO;
import com.club.signup.dto.UpdatePasswordDTO;
import com.club.signup.dto.UpdateProfileDTO;
import com.club.signup.vo.LoginVO;
import com.club.signup.vo.UserProfileVO;

/**
 * 认证相关业务接口
 */
public interface AuthService {

    /**
     * 账号密码登录，返回 JWT 与用户基本信息
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 学生自助注册
     */
    void register(RegisterDTO dto);

    /**
     * 获取当前登录用户资料
     */
    UserProfileVO getCurrentUser();

    /**
     * 修改当前登录用户的个人资料（仅限本人可维护字段）
     *
     * @return 修改后的最新资料
     */
    UserProfileVO updateProfile(UpdateProfileDTO dto);

    /**
     * 修改当前登录用户密码
     */
    void updatePassword(UpdatePasswordDTO dto);

    /**
     * 退出登录（无状态 JWT：服务端仅做记录，客户端删除本地 Token）
     */
    void logout();
}
