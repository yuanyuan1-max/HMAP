package com.hmap.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 * 角色转让请求DTO
 */
@Data
public class TransferRoleRequest {
    
    @NotNull(message = "目标学生ID不能为空")
    private Integer targetStudentId;
    
    @NotNull(message = "新角色不能为空")
    private String newRole;
}
