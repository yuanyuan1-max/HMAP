package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 团队数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamDTO {
    
    private Integer id;
    private String teamName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 只包含基本信息，不包含关联对象
    private Integer projectCount;
    private Integer studentCount;
    private Integer teacherCount;
    private Boolean isSearchable;
    
    // 如果需要详细信息，可以单独查询
    private List<TeamStudentDTO> students;
    private List<TeamTeacherDTO> teachers;
    
    /**
     * 团队学生信息DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamStudentDTO {
        private Integer id;
        private String stdno;
        private String username;
        private String realName;
        private String avatar;
    }
    
    /**
     * 团队教师信息DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamTeacherDTO {
        private Integer id;
        private String username;
        private String teacherNo;
        private String name;
        private String avatar;
    }
}
