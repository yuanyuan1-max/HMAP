package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 模块实体类
 */
@Entity
@Table(name = "Module")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Module {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "module_name", nullable = false, length = 100)
    @NotBlank(message = "模块名称不能为空")
    private String moduleName;
    
    @Column(name = "project_id", nullable = false)
    @NotNull(message = "项目ID不能为空")
    private Integer projectId;
    
    @Column(name = "responsible_student_id")
    private Integer responsibleStudentId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "module_content", columnDefinition = "LONGTEXT")
    private String moduleContent; // 模块内容（支持Markdown/HTML）
    
    @Column(name = "role", length = 50)
    private String role; // 模块对应的角色
    
    @Column(name = "is_template_generated", nullable = false)
    private Boolean isTemplateGenerated = false; // 是否已生成模板
    
    @Column(name = "template_id")
    private Integer templateId; // 使用的模板ID
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // 模块描述
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt; // 更新时间
    
    // 多对一关系：模块属于一个项目
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", insertable = false, updatable = false)
    private Project project;
    
    // 多对一关系：模块由一个学生负责
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsible_student_id", insertable = false, updatable = false)
    private Student responsibleStudent;
    
    // 一对多关系：模块可以有多个评论
    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;
    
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
