package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 团队实体类
 */
@Entity
@Table(name = "Team")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"projects", "students", "teachers"})
@JsonIgnoreProperties({"projects", "students", "teachers"})
public class Team {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "team_name", nullable = false, length = 100)
    @NotBlank(message = "团队名称不能为空")
    private String teamName;
    
    @Column(name = "creator_student_id")
    private Integer creatorStudentId;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 统计字段
    @Column(name = "student_count", nullable = false)
    private Integer studentCount = 0;
    
    @Column(name = "teacher_count", nullable = false)
    private Integer teacherCount = 0;

    @Column(name = "project_count", nullable = false)
    private Integer projectCount = 0;

    @Column(name = "invite_code", length = 8, unique = true)
    private String inviteCode;

    @Column(name = "invite_code_expires_at")
    private LocalDateTime inviteCodeExpiresAt;
    
    @Column(name = "is_searchable", nullable = false)
    private Boolean isSearchable = true;
    
    // 一对多关系：团队可以有多个项目
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Project> projects;
    
    // 多对多关系：团队包含多个学生
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "Team_Member",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id")
    )
    private List<Student> students;
    
    // 多对多关系：团队可以有多个指导老师
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "Teacher_Team",
        joinColumns = @JoinColumn(name = "team_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    private List<Teacher> teachers;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
