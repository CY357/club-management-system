package com.club.signup.service.impl;

import com.club.signup.common.BusinessException;
import com.club.signup.common.ResultCode;
import com.club.signup.common.RoleConstants;
import com.club.signup.dto.LoginDTO;
import com.club.signup.dto.RegisterDTO;
import com.club.signup.dto.UpdatePasswordDTO;
import com.club.signup.dto.UpdateProfileDTO;
import com.club.signup.entity.SysUser;
import com.club.signup.mapper.SysUserMapper;
import com.club.signup.security.JwtTokenProvider;
import com.club.signup.security.LoginUser;
import com.club.signup.security.SecurityUtils;
import com.club.signup.service.AuthService;
import com.club.signup.util.ConfigUtils;
import com.club.signup.vo.LoginVO;
import com.club.signup.vo.UserProfileVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 认证业务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    /** 系统配置读取入口（走 Spring Cache，不直接查表） */
    private final ConfigUtils configUtils;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        String username = loginDTO.getUsername().trim();
        Authentication authentication;
        try {
            // 交由 DaoAuthenticationProvider 校验账号是否存在、密码是否匹配、账号是否被禁用
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, loginDTO.getPassword()));
        } catch (DisabledException e) {
            log.warn("[登录] 账号已被禁用：{}", username);
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        } catch (BadCredentialsException e) {
            log.warn("[登录] 用户名或密码错误：{}", username);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        } catch (AuthenticationException e) {
            log.warn("[登录] 认证失败：{} - {}", username, e.getMessage());
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getUser();

        // 系统维护模式：开启后仅管理员可登录，普通学生/社长一律拦截
        // 配置读取走 ConfigUtils -> 内存缓存，高频登录不会额外压库
        if (configUtils.getBoolean("system.maintenance.mode", false)
                && !RoleConstants.ADMIN.equals(user.getRole())) {
            log.warn("[登录] 系统维护中，拒绝非管理员登录：{}（{}）", user.getUsername(), user.getRole());
            throw new BusinessException(ResultCode.SYSTEM_MAINTENANCE);
        }

        String token = jwtTokenProvider.generateToken(user);
        log.info("[登录] 登录成功：{}（{}）", user.getUsername(), user.getRole());
        return LoginVO.of(user, token, jwtTokenProvider.getExpiration());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        // 学生自主注册总开关：管理员关闭后直接拒绝，避免无效写库
        if (!configUtils.getBoolean("system.register.enabled", true)) {
            throw new BusinessException(ResultCode.REGISTER_CLOSED);
        }

        String username = dto.getUsername().trim();
        // 先做友好提示，最终由唯一索引 uk_user_username 兜底并发场景
        if (sysUserMapper.selectByUsername(username) != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName().trim());
        user.setStudentNo(username);
        user.setGender(0);
        user.setCollege(dto.getCollege().trim());
        user.setMajor(StringUtils.hasText(dto.getMajor()) ? dto.getMajor().trim() : null);
        user.setPhone(StringUtils.hasText(dto.getPhone()) ? dto.getPhone().trim() : null);
        // 自助注册仅开放学生角色，社团负责人由管理员开通
        user.setRole(RoleConstants.STUDENT);
        user.setStatus(1);
        user.setDeleted(0);

        try {
            sysUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }
        log.info("[注册] 学生账号注册成功：{}（{}）", username, user.getRealName());
    }

    @Override
    public UserProfileVO getCurrentUser() {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return UserProfileVO.of(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO updateProfile(UpdateProfileDTO dto) {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 仅构造允许修改的字段，username / role / clubId / password / status 一律不接受前端传值
        SysUser update = new SysUser();
        update.setId(userId);
        if (StringUtils.hasText(dto.getRealName())) {
            update.setRealName(dto.getRealName().trim());
        }
        if (dto.getGender() != null) {
            update.setGender(dto.getGender());
        }
        if (dto.getPhone() != null) {
            update.setPhone(emptyToNull(dto.getPhone()));
        }
        if (dto.getEmail() != null) {
            update.setEmail(emptyToNull(dto.getEmail()));
        }
        if (dto.getCollege() != null) {
            update.setCollege(emptyToNull(dto.getCollege()));
        }
        if (dto.getMajor() != null) {
            update.setMajor(emptyToNull(dto.getMajor()));
        }
        if (dto.getClassName() != null) {
            update.setClassName(emptyToNull(dto.getClassName()));
        }
        if (dto.getAvatar() != null) {
            update.setAvatar(emptyToNull(dto.getAvatar()));
        }
        sysUserMapper.updateById(update);

        log.info("[资料] 用户 {} 修改个人资料成功", user.getUsername());
        return UserProfileVO.of(sysUserMapper.selectById(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(UpdatePasswordDTO dto) {
        Long userId = SecurityUtils.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }
        if (passwordEncoder.matches(dto.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }

        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(update);
        log.info("[密码] 用户 {} 修改密码成功", user.getUsername());
    }

    /**
     * 空串转 null，便于前端「清空可选项」时把字段置空
     */
    private String emptyToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    @Override
    public void logout() {
        // 无状态 JWT 场景下服务端无需处理，前端清除本地 Token 即可；
        // 后续如需强制失效，可在此处接入 Redis Token 黑名单。
        log.info("[登出] 用户 {} 退出登录", SecurityUtils.getLoginUser().getUsername());
    }
}
