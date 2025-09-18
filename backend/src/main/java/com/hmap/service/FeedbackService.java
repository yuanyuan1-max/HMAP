package com.hmap.service;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.FeedbackDTO;
import com.hmap.entity.Feedback;
import com.hmap.repository.FeedbackRepository;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

@Service
public class FeedbackService {
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    private JavaMailSender mailSender;
    
    public FeedbackService() {
        // 初始化邮件发送器
        initMailSender();
    }
    
    private void initMailSender() {
        JavaMailSenderImpl mailSenderImpl = new JavaMailSenderImpl();
        mailSenderImpl.setHost("smtp.qq.com");
        mailSenderImpl.setPort(587);
        mailSenderImpl.setUsername("ljy_nb@qq.com");
        mailSenderImpl.setPassword("kuwgsoareooxbfea");
        
        Properties props = mailSenderImpl.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.qq.com");
        
        this.mailSender = mailSenderImpl;
    }
    
    // 提交反馈
    public ApiResponse<FeedbackDTO> submitFeedback(FeedbackDTO feedbackDTO, Long userId, String userName) {
        try {
            // 创建反馈实体
            Feedback feedback = new Feedback(
                feedbackDTO.getType(),
                feedbackDTO.getPriority(),
                feedbackDTO.getTitle(),
                feedbackDTO.getDescription(),
                feedbackDTO.getContact(),
                userId,
                userName
            );
            
            // 保存到数据库
            Feedback savedFeedback = feedbackRepository.save(feedback);
            
            // 发送邮件通知
            sendFeedbackEmail(savedFeedback);
            
            // 转换为DTO返回
            FeedbackDTO result = EntityToDTOConverter.convertToFeedbackDTO(savedFeedback);
            
            return ApiResponse.success("反馈提交成功，我们会尽快处理您的反馈", result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("反馈提交失败：" + e.getMessage());
        }
    }
    
    // 发送反馈邮件
    private void sendFeedbackEmail(Feedback feedback) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("ljy_nb@qq.com");
            message.setTo("1632431541@qq.com");
            message.setSubject("[HMap系统反馈] " + feedback.getTitle());
            
            String emailContent = buildEmailContent(feedback);
            message.setText(emailContent);
            
            mailSender.send(message);
            System.out.println("反馈邮件发送成功，反馈ID：" + feedback.getId());
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("反馈邮件发送失败：" + e.getMessage());
        }
    }
    
    // 构建邮件内容
    private String buildEmailContent(Feedback feedback) {
        StringBuilder content = new StringBuilder();
        content.append("收到新的系统反馈，详情如下：\n\n");
        
        content.append("反馈ID：").append(feedback.getId()).append("\n");
        content.append("反馈类型：").append(getTypeLabel(feedback.getType())).append("\n");
        content.append("优先级：").append(getPriorityLabel(feedback.getPriority())).append("\n");
        content.append("标题：").append(feedback.getTitle()).append("\n");
        content.append("提交用户：").append(feedback.getUserName()).append(" (ID: ").append(feedback.getUserId()).append(")\n");
        content.append("联系方式：").append(feedback.getContact()).append("\n");
        content.append("提交时间：").append(feedback.getCreatedAt()).append("\n\n");
        
        content.append("详细描述：\n");
        content.append(feedback.getDescription()).append("\n\n");
        
        content.append("请及时处理此反馈。\n");
        content.append("---\n");
        content.append("HMap团队协作管理系统");
        
        return content.toString();
    }
    
    // 获取反馈类型标签
    private String getTypeLabel(String type) {
        switch (type) {
            case "feature": return "功能建议";
            case "bug": return "问题反馈";
            case "ui": return "界面优化";
            case "performance": return "性能问题";
            case "other": return "其他";
            default: return type;
        }
    }
    
    // 获取优先级标签
    private String getPriorityLabel(String priority) {
        switch (priority) {
            case "low": return "低";
            case "medium": return "中";
            case "high": return "高";
            case "urgent": return "紧急";
            default: return priority;
        }
    }
    
    // 获取所有反馈
    public ApiResponse<List<FeedbackDTO>> getAllFeedbacks() {
        try {
            List<Feedback> feedbacks = feedbackRepository.findAll();
            List<FeedbackDTO> feedbackDTOs = feedbacks.stream()
                .map(EntityToDTOConverter::convertToFeedbackDTO)
                .collect(Collectors.toList());
            
            return ApiResponse.success("获取反馈列表成功", feedbackDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取反馈列表失败：" + e.getMessage());
        }
    }
    
    // 根据用户ID获取反馈
    public ApiResponse<List<FeedbackDTO>> getFeedbacksByUser(Long userId) {
        try {
            List<Feedback> feedbacks = feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
            List<FeedbackDTO> feedbackDTOs = feedbacks.stream()
                .map(EntityToDTOConverter::convertToFeedbackDTO)
                .collect(Collectors.toList());
            
            return ApiResponse.success("获取用户反馈成功", feedbackDTOs);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取用户反馈失败：" + e.getMessage());
        }
    }
    
    // 更新反馈状态
    public ApiResponse<FeedbackDTO> updateFeedbackStatus(Long feedbackId, String status, String adminReply) {
        try {
            Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在"));
            
            feedback.setStatus(status);
            if (adminReply != null && !adminReply.trim().isEmpty()) {
                feedback.setAdminReply(adminReply);
                feedback.setRepliedAt(LocalDateTime.now());
            }
            
            Feedback savedFeedback = feedbackRepository.save(feedback);
            FeedbackDTO result = EntityToDTOConverter.convertToFeedbackDTO(savedFeedback);
            
            return ApiResponse.success("反馈状态更新成功", result);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("反馈状态更新失败：" + e.getMessage());
        }
    }
}
