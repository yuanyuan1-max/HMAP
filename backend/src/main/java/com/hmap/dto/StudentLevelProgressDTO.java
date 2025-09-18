package com.hmap.dto;

import java.time.LocalDateTime;

public class StudentLevelProgressDTO {
    private Integer id;
    private Integer studentId;
    private String studentName;
    private Integer moduleId;
    private String moduleName;
    private Integer levelNumber;
    private Boolean isCompleted;
    private Boolean isUnlocked;
    private LocalDateTime completedAt;
    private LocalDateTime unlockedAt;
    private LocalDateTime createdAt;

    public StudentLevelProgressDTO() {}

    public StudentLevelProgressDTO(Integer id, Integer studentId, String studentName, 
                                 Integer moduleId, String moduleName, Integer levelNumber,
                                 Boolean isCompleted, Boolean isUnlocked, 
                                 LocalDateTime completedAt, LocalDateTime unlockedAt, 
                                 LocalDateTime createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.moduleId = moduleId;
        this.moduleName = moduleName;
        this.levelNumber = levelNumber;
        this.isCompleted = isCompleted;
        this.isUnlocked = isUnlocked;
        this.completedAt = completedAt;
        this.unlockedAt = unlockedAt;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }
    
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    
    public Integer getModuleId() { return moduleId; }
    public void setModuleId(Integer moduleId) { this.moduleId = moduleId; }
    
    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }
    
    public Integer getLevelNumber() { return levelNumber; }
    public void setLevelNumber(Integer levelNumber) { this.levelNumber = levelNumber; }
    
    public Boolean getIsCompleted() { return isCompleted; }
    public void setIsCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; }
    
    public Boolean getIsUnlocked() { return isUnlocked; }
    public void setIsUnlocked(Boolean isUnlocked) { this.isUnlocked = isUnlocked; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    
    public LocalDateTime getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
