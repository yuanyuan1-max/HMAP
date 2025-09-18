package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/stats")
@CrossOrigin(origins = "*")
public class StatsController {
    
    @Autowired
    private StatsService statsService;
    
    /**
     * 获取用户统计数据
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<Map<String, Object>> getUserStats(@PathVariable Integer userId,
                                                         @RequestParam String userType) {
        try {
            Map<String, Object> stats = statsService.getUserStats(userId, userType);
            return ApiResponse.success("获取统计数据成功", stats);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取系统总体统计
     */
    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> getOverviewStats() {
        try {
            Map<String, Object> stats = statsService.getOverviewStats();
            return ApiResponse.success("获取总体统计成功", stats);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
