package com.club.signup;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 高校社团活动报名管理系统 启动类
 *
 * @author club-signup
 */
@SpringBootApplication
@MapperScan("com.club.signup.mapper")
@EnableScheduling
public class ClubSignupApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClubSignupApplication.class, args);
    }
}
