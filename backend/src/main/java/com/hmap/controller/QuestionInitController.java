package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.service.QuestionDataInitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/question-init")
@CrossOrigin(origins = "*")
public class QuestionInitController {
    
    private static final Logger logger = LoggerFactory.getLogger(QuestionInitController.class);
    
    @Autowired
    private QuestionDataInitService questionDataInitService;
    
    /**
     * 检查题目数据状态
     */
    @GetMapping("/status")
    public ApiResponse<String> checkQuestionDataStatus() {
        try {
            boolean isInitialized = questionDataInitService.isQuestionDataInitialized();
            String stats = questionDataInitService.getQuestionDataStats();
            
            if (isInitialized) {
                return ApiResponse.success("题目数据已初始化", stats);
            } else {
                return ApiResponse.error("题目数据未初始化，请执行SQL脚本。当前状态: " + stats);
            }
        } catch (Exception e) {
            logger.error("检查题目数据状态失败", e);
            return ApiResponse.error("检查题目数据状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取题目数据统计信息
     */
    @GetMapping("/stats")
    public ApiResponse<String> getQuestionDataStats() {
        try {
            String stats = questionDataInitService.getQuestionDataStats();
            return ApiResponse.success("获取统计信息成功", stats);
        } catch (Exception e) {
            logger.error("获取题目数据统计信息失败", e);
            return ApiResponse.error("获取统计信息失败: " + e.getMessage());
        }
    }
}
