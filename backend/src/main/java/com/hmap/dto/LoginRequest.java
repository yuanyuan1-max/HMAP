package com.hmap.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {
    
    @NotBlank(message = "学号不能为空")
    private String stdno;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    private String realName;
    
    private String userType; // "student" 或 "teacher"
}
