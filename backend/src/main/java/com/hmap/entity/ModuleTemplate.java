package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 模块模板实体类
 */
@Entity
@Table(name = "module_template")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ModuleTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "template_name", nullable = false, length = 100)
    @NotBlank(message = "模板名称不能为空")
    private String templateName;
    
    @Column(name = "role", nullable = false, length = 50)
    @NotBlank(message = "角色不能为空")
    private String role; // 角色：CEO, 技术负责人, 产品经理, 设计师, 测试工程师等
    
    @Column(name = "template_content", columnDefinition = "TEXT")
    private String templateContent; // 模板内容（HTML/Markdown格式）
    
    @Column(name = "description", length = 500)
    private String description; // 模板描述
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true; // 是否启用
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
