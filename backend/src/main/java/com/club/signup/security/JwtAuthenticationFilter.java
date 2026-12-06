package com.club.signup.security;

import com.club.signup.entity.SysUser;
import com.club.signup.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 认证过滤器
 * <p>
 * 从请求头 Authorization: Bearer xxx 中解析 Token，
 * 校验通过后查询用户最新状态并写入 SecurityContext，
 * 若 Token 缺失或非法则不设置认证信息，交由 EntryPoint 返回 401。
 * <p>
 * 注意：本过滤器由 SecurityConfig 通过 new 创建并加入过滤器链，
 * 不标注 @Component，避免被 Spring Boot 重复注册到 Servlet 容器。
 */
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserMapper sysUserMapper;
    private final String headerName;
    private final String tokenPrefix;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                   SysUserMapper sysUserMapper,
                                   String headerName,
                                   String tokenPrefix) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.sysUserMapper = sysUserMapper;
        this.headerName = headerName;
        this.tokenPrefix = tokenPrefix;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token)
                && SecurityContextHolder.getContext().getAuthentication() == null
                && jwtTokenProvider.validateToken(token)) {
            Long userId = jwtTokenProvider.getUserId(token);
            // 每次请求读取数据库：保证账号被禁用、删除后 Token 立即失效
            SysUser user = sysUserMapper.selectById(userId);
            if (user != null && user.getStatus() != null && user.getStatus() == 1) {
                LoginUser loginUser = new LoginUser(user);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 Token
     */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(headerName);
        if (StringUtils.hasText(header) && header.startsWith(tokenPrefix)) {
            return header.substring(tokenPrefix.length()).trim();
        }
        return null;
    }
}
