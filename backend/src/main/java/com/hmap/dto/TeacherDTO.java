package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 教师数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDTO {
    
    private Integer id;
    private String username;
    // private String teacherNo;
    private String name;
    private String avatar;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 只包含基本信息，不包含关联对象
    private Integer teamCount;
    private Integer commentCount;
}
