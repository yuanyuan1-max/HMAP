package com.hmap.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建文档请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDocumentRequest {
    
    @NotNull(message = "模块ID不能为空")
    private Integer moduleId;
    
    @NotBlank(message = "文档标题不能为空")
    private String title;
    
    @NotBlank(message = "文档内容不能为空")
    private String content;
    
    private String role;
    
    @NotNull(message = "作者ID不能为空")
    private Integer authorId;
    
    @NotBlank(message = "作者类型不能为空")
    private String authorType;
}
