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
 * 学生实体类
 */
@Entity
@Table(name = "Student")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "stdno", unique = true, nullable = false, length = 50)
    @NotBlank(message = "学号不能为空")
    private String stdno;
    
    @Column(name = "username", unique = true, nullable = false, length = 50)
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @Column(name = "password", nullable = false)
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @Column(name = "real_name", nullable = false, length = 50)
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    
    @Column(name = "avatar", length = 255)
    private String avatar;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 一对多关系：学生可以负责多个模块
    @OneToMany(mappedBy = "responsibleStudent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Module> responsibleModules;
    
    // 多对多关系：学生可以属于多个团队
    @ManyToMany(mappedBy = "students", fetch = FetchType.LAZY)
    private List<Team> teams;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
