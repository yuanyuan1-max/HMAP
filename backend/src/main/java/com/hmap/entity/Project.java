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
 * 项目实体类
 */
@Entity
@Table(name = "Project")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "project_name", nullable = false, length = 100)
    @NotBlank(message = "项目名称不能为空")
    private String projectName;
    
    @Column(name = "competition_type", nullable = false, length = 100)
    @NotBlank(message = "比赛类型不能为空")
    private String competitionType;
    
    @Column(name = "team_id", nullable = false)
    @NotNull(message = "团队ID不能为空")
    private Integer teamId;
    
    @Column(name = "creator_student_id")
    private Integer creatorStudentId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 统计字段
    @Column(name = "module_count", nullable = false)
    private Integer moduleCount = 0;
    
    // 多对一关系：项目属于一个团队
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", insertable = false, updatable = false)
    private Team team;
    
    // 一对多关系：项目包含多个模块
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Module> modules;
    
    // 一对多关系：项目可以有多个评论
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
