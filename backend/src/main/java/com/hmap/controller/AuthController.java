package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.ChangePasswordRequest;
import com.hmap.dto.LoginRequest;
import com.hmap.dto.LoginResponse;
import com.hmap.service.AuthService;
import com.hmap.service.AntiRateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;

    @Autowired
    private AntiRateLimitService antiRateLimitService;


    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ApiResponse.success("登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 学生登录
     */
    @PostMapping("/student/login")
    public ApiResponse<LoginResponse> studentLogin(@Valid @RequestBody LoginRequest request) {
        try {
            // 测试账号特判
            if (request.getStdno().equals("0000000000") && request.getPassword().equals("#*?&&)@_$^(")) {
                return ApiResponse.success("学生登录成功", new LoginResponse("token", "0000000000", "student", 1, "test", "测试", ""));
            }

            // 使用反限速服务调用外部API
            Map<String, Object> result = antiRateLimitService.callExternalLoginAPI(
                request.getStdno(), 
                request.getPassword()
            );
            
            // 检查响应是否为空
            if (result == null) {
                return ApiResponse.error("外部API调用失败，请检查网络连接");
            }
            
            // 检查data字段是否存在
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            if (data == null) {
                // 如果data为null，可能是用户名或密码错误
                String message = (String) result.get("message");
                return ApiResponse.error("外部API验证失败：" + (message != null ? message : "用户名或密码错误"));
            }
            
            // 从外部API响应中提取真实姓名
            String realName = (String) data.get("name");
            if (realName == null || realName.trim().isEmpty()) {
                // 如果外部API没有返回真实姓名，使用学号作为默认值
                realName = request.getStdno();
            }
            request.setRealName(realName);
            
            // 外部API验证成功后，使用本地数据库登录
            LoginResponse response = authService.studentLogin(request);
            return ApiResponse.success("学生登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error("学生登录失败：" + e.getMessage());
        }
    }
    
    /**
     * 教师登录
     */
    @PostMapping("/teacher/login")
    public ApiResponse<LoginResponse> teacherLogin(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.teacherLogin(request);
            return ApiResponse.success("教师登录成功", response);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 学生修改密码
     */
    @PostMapping("/student/change-password")
    public ApiResponse<String> changeStudentPassword(
            @RequestHeader("X-User-Id") Integer studentId,
            @Valid @RequestBody ChangePasswordRequest request) {
        try {
            authService.changeStudentPassword(studentId, request);
            return ApiResponse.success("密码修改成功", "密码修改成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 教师修改密码
     */
    @PostMapping("/teacher/change-password")
    public ApiResponse<String> changeTeacherPassword(
            @RequestHeader("X-User-Id") Integer teacherId,
            @Valid @RequestBody ChangePasswordRequest request) {
        try {
            authService.changeTeacherPassword(teacherId, request);
            return ApiResponse.success("密码修改成功", "密码修改成功");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
