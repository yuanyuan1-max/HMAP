package com.hmap.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建团队请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTeamRequest {
    
    @NotBlank(message = "团队名称不能为空")
    private String teamName;
    
    @NotNull(message = "创建者学生ID不能为空")
    private Integer creatorStudentId;
    
    @NotNull(message = "指导老师ID不能为空")
    private Integer teacherId;
}
