package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 学生数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    
    private Integer id;
    private String stdno;
    private String username;
    private String realName;
    private String avatar;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 只包含基本信息，不包含关联对象
    private Integer teamCount;
    private Integer responsibleModuleCount;
    
    // 在团队中的职位
    private String role;
}
