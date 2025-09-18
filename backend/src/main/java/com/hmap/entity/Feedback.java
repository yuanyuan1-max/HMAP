package com.hmap.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks")
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String type; // 反馈类型：feature, bug, ui, performance, other
    
    @Column(nullable = false)
    private String priority; // 优先级：low, medium, high, urgent
    
    @Column(nullable = false, length = 100)
    private String title; // 反馈标题
    
    @Column(nullable = false, length = 1000)
    private String description; // 详细描述
    
    @Column(nullable = false, length = 50)
    private String contact; // 联系方式
    
    @Column(name = "user_id")
    private Long userId; // 提交用户ID
    
    @Column(name = "user_name")
    private String userName; // 提交用户名
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "status", nullable = false)
    private String status = "pending"; // 状态：pending, processing, resolved, closed
    
    @Column(name = "admin_reply", length = 1000)
    private String adminReply; // 管理员回复
    
    @Column(name = "replied_at")
    private LocalDateTime repliedAt;
    
    // 构造函数
    public Feedback() {}
    
    public Feedback(String type, String priority, String title, String description, 
                   String contact, Long userId, String userName) {
        this.type = type;
        this.priority = priority;
        this.title = title;
        this.description = description;
        this.contact = contact;
        this.userId = userId;
        this.userName = userName;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getContact() {
        return contact;
    }
    
    public void setContact(String contact) {
        this.contact = contact;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getAdminReply() {
        return adminReply;
    }
    
    public void setAdminReply(String adminReply) {
        this.adminReply = adminReply;
    }
    
    public LocalDateTime getRepliedAt() {
        return repliedAt;
    }
    
    public void setRepliedAt(LocalDateTime repliedAt) {
        this.repliedAt = repliedAt;
    }
}
