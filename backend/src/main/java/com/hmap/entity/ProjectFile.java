package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 项目文件实体类
 */
@Entity
@Table(name = "Project_File")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectFile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "file_name", nullable = false, length = 255)
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    
    @Column(name = "original_name", nullable = false, length = 255)
    @NotBlank(message = "原始文件名不能为空")
    private String originalName;
    
    @Column(name = "file_path", nullable = false, length = 500)
    @NotBlank(message = "文件路径不能为空")
    private String filePath;
    
    @Column(name = "file_size")
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;
    
    @Column(name = "file_type", length = 100)
    private String fileType;
    
    @Column(name = "module_id")
    private Integer moduleId;
    
    @Column(name = "project_id")
    private Integer projectId;
    
    @Column(name = "uploader_id", nullable = false)
    @NotNull(message = "上传者ID不能为空")
    private Integer uploaderId;
    
    @Column(name = "uploader_type", nullable = false, length = 20)
    @NotBlank(message = "上传者类型不能为空")
    private String uploaderType; // "student" 或 "teacher"
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "content", columnDefinition = "LONGTEXT")
    private String content;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 多对一关系：文件属于一个模块
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", insertable = false, updatable = false)
    private Module module;
    
    // 多对一关系：文件属于一个项目
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", insertable = false, updatable = false)
    private Project project;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
