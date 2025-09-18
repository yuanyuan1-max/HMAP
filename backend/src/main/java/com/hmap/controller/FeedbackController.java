package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.FeedbackDTO;
import com.hmap.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    
    @Autowired
    private FeedbackService feedbackService;
    
    /**
     * 提交反馈
     */
    @PostMapping
    public ApiResponse<FeedbackDTO> submitFeedback(
            @RequestBody FeedbackDTO feedbackDTO,
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Name") String userName) {
        try {
            // 解码中文用户名
            String decodedUserName = URLDecoder.decode(userName, StandardCharsets.UTF_8.toString());
            return feedbackService.submitFeedback(feedbackDTO, userId, decodedUserName);
        } catch (UnsupportedEncodingException e) {
            // 如果解码失败，使用原始用户名
            return feedbackService.submitFeedback(feedbackDTO, userId, userName);
        }
    }
    
    /**
     * 获取所有反馈（管理员）
     */
    @GetMapping
    public ApiResponse<List<FeedbackDTO>> getAllFeedbacks() {
        return feedbackService.getAllFeedbacks();
    }
    
    /**
     * 获取用户反馈
     */
    @GetMapping("/user/{userId}")
    public ApiResponse<List<FeedbackDTO>> getFeedbacksByUser(@PathVariable Long userId) {
        return feedbackService.getFeedbacksByUser(userId);
    }
    
    /**
     * 更新反馈状态（管理员）
     */
    @PutMapping("/{feedbackId}/status")
    public ApiResponse<FeedbackDTO> updateFeedbackStatus(
            @PathVariable Long feedbackId,
            @RequestParam String status,
            @RequestParam(required = false) String adminReply) {
        return feedbackService.updateFeedbackStatus(feedbackId, status, adminReply);
    }
}
