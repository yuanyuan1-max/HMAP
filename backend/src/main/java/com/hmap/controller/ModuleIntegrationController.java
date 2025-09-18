package com.hmap.controller;

import com.hmap.entity.ModuleIntegration;
import com.hmap.service.ModuleIntegrationService;
import com.hmap.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模块整合控制器
 */
@RestController
@RequestMapping("/module-integrations")
@CrossOrigin(origins = "*")
public class ModuleIntegrationController {
    
    @Autowired
    private ModuleIntegrationService moduleIntegrationService;
    
    /**
     * 创建模块整合
     */
    @PostMapping
    public ApiResponse<ModuleIntegration> createIntegration(
            @RequestParam Integer projectId,
            @RequestParam String integrationName,
            @RequestParam List<Integer> moduleIds,
            @RequestParam Integer creatorId) {
        try {
            ModuleIntegration integration = moduleIntegrationService.createIntegration(
                projectId, integrationName, moduleIds, creatorId);
            return ApiResponse.success(integration);
        } catch (Exception e) {
            return ApiResponse.error("创建整合失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新整合内容
     */
    @PutMapping("/{integrationId}")
    public ApiResponse<ModuleIntegration> updateIntegration(
            @PathVariable Integer integrationId,
            @RequestParam String integrationName,
            @RequestParam List<Integer> moduleIds,
            @RequestParam(required = false) String customContent) {
        try {
            ModuleIntegration integration = moduleIntegrationService.updateIntegration(
                integrationId, integrationName, moduleIds, customContent);
            return ApiResponse.success(integration);
        } catch (Exception e) {
            return ApiResponse.error("更新整合失败: " + e.getMessage());
        }
    }
    
    /**
     * 发布整合
     */
    @PutMapping("/{integrationId}/publish")
    public ApiResponse<ModuleIntegration> publishIntegration(@PathVariable Integer integrationId) {
        try {
            ModuleIntegration integration = moduleIntegrationService.publishIntegration(integrationId);
            return ApiResponse.success(integration);
        } catch (Exception e) {
            return ApiResponse.error("发布整合失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取项目的整合记录
     */
    @GetMapping("/project/{projectId}")
    public ApiResponse<List<ModuleIntegration>> getProjectIntegrations(@PathVariable Integer projectId) {
        try {
            List<ModuleIntegration> integrations = moduleIntegrationService.getProjectIntegrations(projectId);
            return ApiResponse.success(integrations);
        } catch (Exception e) {
            return ApiResponse.error("获取整合记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取项目的已发布整合
     */
    @GetMapping("/project/{projectId}/published")
    public ApiResponse<List<ModuleIntegration>> getPublishedIntegrations(@PathVariable Integer projectId) {
        try {
            List<ModuleIntegration> integrations = moduleIntegrationService.getPublishedIntegrations(projectId);
            return ApiResponse.success(integrations);
        } catch (Exception e) {
            return ApiResponse.error("获取已发布整合失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除整合记录
     */
    @DeleteMapping("/{integrationId}")
    public ApiResponse<String> deleteIntegration(@PathVariable Integer integrationId) {
        try {
            moduleIntegrationService.deleteIntegration(integrationId);
            return ApiResponse.success("删除成功");
        } catch (Exception e) {
            return ApiResponse.error("删除整合失败: " + e.getMessage());
        }
    }
}
