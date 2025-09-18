package com.hmap.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 模块数据传输对象
 * 用于避免实体类循环引用问题
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModuleDTO {
    
    private Integer id;
    private String moduleName;
    private Integer projectId;
    private Integer responsibleStudentId;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    // 新增字段
    private String moduleContent;  // 模块内容
    private String role;  // 模块对应的角色
    private Boolean isTemplateGenerated;  // 是否已生成模板
    private Integer templateId;  // 使用的模板ID
    private String description;  // 模块描述
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;  // 更新时间
    
    // 只包含基本信息，不包含关联对象
    private Integer commentCount;
    
    // 关联数据 - 用于前端显示
    private String projectName;  // 项目名称
    private String responsibleStudentName;  // 负责人姓名
    private String responsibleStudentAvatar;  // 负责人头像
}
