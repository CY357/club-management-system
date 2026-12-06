package com.club.signup.config;

import com.club.signup.mapper.SysUserMapper;
import com.club.signup.security.JwtAuthenticationFilter;
import com.club.signup.security.JwtTokenProvider;
import com.club.signup.security.RestAccessDeniedHandler;
import com.club.signup.security.RestAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Spring Security 配置
 * <p>
 * 采用无状态（STATELESS）JWT 认证：
 * 1. 关闭 session、CSRF、表单登录与 HTTP Basic；
 * 2. JwtAuthenticationFilter 在用户名密码过滤器之前解析 Token；
 * 3. 未认证返回 401 JSON，权限不足返回 403 JSON；
 * 4. 接口级角色控制通过 @PreAuthorize 完成（@EnableGlobalMethodSecurity）。
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserMapper sysUserMapper;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final List<String> allowedOrigins;
    private final String jwtHeader;
    private final String jwtPrefix;

    public SecurityConfig(JwtTokenProvider jwtTokenProvider,
                          SysUserMapper sysUserMapper,
                          RestAuthenticationEntryPoint authenticationEntryPoint,
                          RestAccessDeniedHandler accessDeniedHandler,
                          @Value("${app.cors.allowed-origins}") List<String> allowedOrigins,
                          @Value("${jwt.header:Authorization}") String jwtHeader,
                          @Value("${jwt.prefix:Bearer }") String jwtPrefix) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.sysUserMapper = sysUserMapper;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.allowedOrigins = allowedOrigins;
        this.jwtHeader = jwtHeader;
        this.jwtPrefix = jwtPrefix;
    }

    /**
     * 密码编码器：BCrypt（强度 10），数据库中只保存密文
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * 认证管理器：登录时由 AuthService 调用
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .cors().configurationSource(corsConfigurationSource())
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .exceptionHandling()
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler)
                .and()
                .authorizeRequests()
                    // 预检请求放行
                    .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    // 登录、注册、错误页面放行，其余接口一律要求认证
                    .antMatchers("/api/auth/login", "/api/auth/register", "/error").permitAll()
                    // 按角色的 URL 级拦截（与 Controller 上的 @PreAuthorize 形成双保险）
                    .antMatchers("/api/admin/**").hasRole("ADMIN")
                    .antMatchers("/api/president/**").hasRole("PRESIDENT")
                    // 学生端接口：学生与社长都可访问（社长本身也是学生身份）
                    .antMatchers("/api/student/**").hasAnyRole("STUDENT", "PRESIDENT")
                    .anyRequest().authenticated()
                .and()
                .formLogin().disable()
                .httpBasic().disable()
                .logout().disable();

        // Token 解析过滤器前置到用户名密码认证之前
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * 手动创建过滤器，避免 @Component 导致被 Servlet 容器重复注册
     */
    private JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenProvider, sysUserMapper, jwtHeader, jwtPrefix);
    }

    /**
     * 跨域配置：开发环境前端 8081 直连后端 8080 时使用
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(allowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Collections.singletonList("*"));
        // 导出 Excel 时前端需要读取文件名
        configuration.setExposedHeaders(Arrays.asList("Content-Disposition"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
