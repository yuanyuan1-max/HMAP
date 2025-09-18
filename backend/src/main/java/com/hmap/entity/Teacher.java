package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师实体类
 */
@Entity
@Table(name = "Teacher")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Teacher {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "username", unique = true, nullable = false, length = 50)
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @Column(name = "password", nullable = false)
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @Column(name = "teacher_no", unique = true, nullable = false, length = 50)
    @NotBlank(message = "工号不能为空")
    private String teacherNo;
    
    @Column(name = "name", nullable = false, length = 50)
    @NotBlank(message = "教师姓名不能为空")
    private String name;
    
    @Column(name = "avatar", length = 255)
    private String avatar;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 多对多关系：教师可以指导多个团队
    @ManyToMany(mappedBy = "teachers", fetch = FetchType.LAZY)
    private List<Team> teams;
    
    // 一对多关系：教师可以发表多个评论
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
