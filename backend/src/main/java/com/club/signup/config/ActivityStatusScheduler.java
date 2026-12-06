package com.club.signup.config;

import com.club.signup.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 活动状态定时流转任务
 * <p>
 * 每分钟扫描一次：
 * 已发布(2) 且活动开始时间已到 -> 进行中(3)
 * 进行中(3) 且活动结束时间已过 -> 已结束(4)
 * <p>
 * 学生端 / 管理员端列表查询时也会主动触发一次，保证状态实时。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ActivityStatusScheduler {

    private final ActivityService activityService;

    @Scheduled(initialDelay = 15000, fixedDelay = 60000)
    public void refreshActivityStatus() {
        try {
            activityService.refreshTimeBasedStatus();
        } catch (Exception e) {
            log.warn("[活动状态] 定时流转失败：{}", e.getMessage());
        }
    }
}
