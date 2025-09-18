package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.entity.ModuleTemplate;
import com.hmap.service.ModuleTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 模块模板控制器
 */
@RestController
@RequestMapping("/module-templates")
@CrossOrigin(origins = "*")
public class ModuleTemplateController {
    
    @Autowired
    private ModuleTemplateService moduleTemplateService;
    
    /**
     * 根据角色获取默认模板
     */
    @GetMapping("/default/{role}")
    public ApiResponse<ModuleTemplate> getDefaultTemplateByRole(@PathVariable String role) {
        try {
            ModuleTemplate template = moduleTemplateService.getDefaultTemplateByRole(role);
            if (template != null) {
                return ApiResponse.success("获取模板成功", template);
            } else {
                return ApiResponse.error("未找到该角色的模板");
            }
        } catch (Exception e) {
            return ApiResponse.error("获取模板失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有启用的模板
     */
    @GetMapping
    public ApiResponse<java.util.List<ModuleTemplate>> getAllActiveTemplates() {
        try {
            java.util.List<ModuleTemplate> templates = moduleTemplateService.getAllActiveTemplates();
            return ApiResponse.success("获取模板列表成功", templates);
        } catch (Exception e) {
            return ApiResponse.error("获取模板列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据角色获取模板列表
     */
    @GetMapping("/role/{role}")
    public ApiResponse<java.util.List<ModuleTemplate>> getTemplatesByRole(@PathVariable String role) {
        try {
            java.util.List<ModuleTemplate> templates = moduleTemplateService.getTemplatesByRole(role);
            return ApiResponse.success("获取角色模板成功", templates);
        } catch (Exception e) {
            return ApiResponse.error("获取角色模板失败: " + e.getMessage());
        }
    }
}