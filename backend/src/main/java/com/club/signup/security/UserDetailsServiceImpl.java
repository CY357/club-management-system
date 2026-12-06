package com.club.signup.security;

import com.club.signup.entity.SysUser;
import com.club.signup.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 用户认证信息加载：账号密码登录时由 DaoAuthenticationProvider 调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            log.info("[认证] 账号不存在：{}", username);
            throw new UsernameNotFoundException("账号不存在：" + username);
        }
        return new LoginUser(user);
    }
}
