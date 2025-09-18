package com.hmap.config;

import com.hmap.service.AntiRateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务配置
 */
@Component
public class ScheduledTasks {
    
    @Autowired
    private AntiRateLimitService antiRateLimitService;
    
    /**
     * 每5分钟清理一次过期缓存
     */
    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    public void cleanExpiredCache() {
        antiRateLimitService.cleanExpiredCache();
    }
}
