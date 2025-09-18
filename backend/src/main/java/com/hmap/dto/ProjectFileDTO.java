package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 项目文件数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectFileDTO {
    
    private Integer id;
    private String fileName;
    private String originalName;  // 前端需要的字段名
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Integer moduleId;
    private Integer projectId;
    private Integer studentId;
    private Integer teacherId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;  // 前端需要的字段名
    
    // 前端需要的上传者信息
    private Integer uploaderId;
    private String uploaderType;
}
