package com.hmap.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    
    private String token;
    private String no;
    private String userType;
    private Integer userId;
    private String username;
    private String realName;
    private String avatar;
}
