package com.hmap.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Student_Level_Progress")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StudentLevelProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private QuestionModule questionModule;
    
    @Column(name = "level_number", nullable = false)
    private Integer levelNumber;
    
    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;
    
    @Column(name = "is_unlocked", nullable = false)
    private Boolean isUnlocked = false;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    // 构造函数
    public StudentLevelProgress() {}
    
    public StudentLevelProgress(Student student, QuestionModule questionModule, Integer levelNumber) {
        this.student = student;
        this.questionModule = questionModule;
        this.levelNumber = levelNumber;
        this.isCompleted = false;
        this.isUnlocked = (levelNumber == 1); // 第1关默认解锁
        this.createdAt = LocalDateTime.now();
        if (this.isUnlocked) {
            this.unlockedAt = LocalDateTime.now();
        }
    }
    
    // Getter和Setter方法
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public QuestionModule getQuestionModule() {
        return questionModule;
    }
    
    public void setQuestionModule(QuestionModule questionModule) {
        this.questionModule = questionModule;
    }
    
    public Integer getLevelNumber() {
        return levelNumber;
    }
    
    public void setLevelNumber(Integer levelNumber) {
        this.levelNumber = levelNumber;
    }
    
    public Boolean getIsCompleted() {
        return isCompleted;
    }
    
    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
        if (isCompleted && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        }
    }
    
    public Boolean getIsUnlocked() {
        return isUnlocked;
    }
    
    public void setIsUnlocked(Boolean isUnlocked) {
        this.isUnlocked = isUnlocked;
        if (isUnlocked && this.unlockedAt == null) {
            this.unlockedAt = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }
    
    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
