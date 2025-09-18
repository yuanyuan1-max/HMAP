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
 * 模块整合实体类
 */
@Entity
@Table(name = "module_integration")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ModuleIntegration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "project_id", nullable = false)
    @NotNull(message = "项目ID不能为空")
    private Integer projectId;
    
    @Column(name = "integration_name", nullable = false, length = 100)
    @NotBlank(message = "整合名称不能为空")
    private String integrationName;
    
    @Column(name = "integration_content", columnDefinition = "LONGTEXT")
    private String integrationContent; // 整合后的内容
    
    @Column(name = "integrated_modules", columnDefinition = "TEXT")
    private String integratedModules; // 已整合的模块ID列表，JSON格式
    
    @Column(name = "creator_id", nullable = false)
    @NotNull(message = "创建者ID不能为空")
    private Integer creatorId; // 创建者ID（通常是CEO）
    
    @Column(name = "status", nullable = false, length = 20)
    private String status = "DRAFT"; // 状态：DRAFT, PUBLISHED, ARCHIVED
    
    @Column(name = "version", nullable = false)
    private Integer version = 1; // 版本号
    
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
