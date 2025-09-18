package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentDTO {
    
    private Integer id;
    private Integer teacherId;
    private Integer projectId;
    private Integer moduleId;
    private String content;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 老师信息
    private TeacherInfo teacher;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeacherInfo {
        private Integer id;
        private String realName;
        private String username;
        private String avatar;
    }
}
