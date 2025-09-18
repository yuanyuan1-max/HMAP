package com.hmap.service;

import com.hmap.entity.ModuleIntegration;
import com.hmap.entity.Module;
import com.hmap.repository.ModuleIntegrationRepository;
import com.hmap.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 模块整合服务类
 */
@Service
@Transactional
public class ModuleIntegrationService {
    
    @Autowired
    private ModuleIntegrationRepository moduleIntegrationRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    /**
     * 创建模块整合
     */
    public ModuleIntegration createIntegration(Integer projectId, String integrationName, 
                                             List<Integer> moduleIds, Integer creatorId) {
        // 获取要整合的模块
        List<Module> modules = moduleRepository.findAllById(moduleIds);
        
        // 生成整合内容
        String integrationContent = generateIntegrationContent(modules);
        
        // 获取下一个版本号
        Integer nextVersion = getNextVersion(projectId);
        
        // 创建整合记录
        ModuleIntegration integration = new ModuleIntegration();
        integration.setProjectId(projectId);
        integration.setIntegrationName(integrationName);
        integration.setIntegrationContent(integrationContent);
        integration.setIntegratedModules(moduleIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        integration.setCreatorId(creatorId);
        integration.setStatus("DRAFT");
        integration.setVersion(nextVersion);
        
        return moduleIntegrationRepository.save(integration);
    }
    
    /**
     * 更新整合内容
     */
    public ModuleIntegration updateIntegration(Integer integrationId, String integrationName, 
                                             List<Integer> moduleIds, String customContent) {
        Optional<ModuleIntegration> integrationOpt = moduleIntegrationRepository.findById(integrationId);
        if (!integrationOpt.isPresent()) {
            throw new RuntimeException("整合记录不存在");
        }
        
        ModuleIntegration integration = integrationOpt.get();
        integration.setIntegrationName(integrationName);
        integration.setIntegratedModules(moduleIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        
        if (customContent != null && !customContent.trim().isEmpty()) {
            // 使用自定义内容
            integration.setIntegrationContent(customContent);
        } else {
            // 重新生成整合内容
            List<Module> modules = moduleRepository.findAllById(moduleIds);
            integration.setIntegrationContent(generateIntegrationContent(modules));
        }
        
        integration.setUpdatedAt(LocalDateTime.now());
        
        return moduleIntegrationRepository.save(integration);
    }
    
    /**
     * 发布整合
     */
    public ModuleIntegration publishIntegration(Integer integrationId) {
        Optional<ModuleIntegration> integrationOpt = moduleIntegrationRepository.findById(integrationId);
        if (!integrationOpt.isPresent()) {
            throw new RuntimeException("整合记录不存在");
        }
        
        ModuleIntegration integration = integrationOpt.get();
        integration.setStatus("PUBLISHED");
        integration.setUpdatedAt(LocalDateTime.now());
        
        return moduleIntegrationRepository.save(integration);
    }
    
    /**
     * 获取项目的整合记录
     */
    public List<ModuleIntegration> getProjectIntegrations(Integer projectId) {
        return moduleIntegrationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }
    
    /**
     * 获取项目的已发布整合
     */
    public List<ModuleIntegration> getPublishedIntegrations(Integer projectId) {
        return moduleIntegrationRepository.findPublishedByProjectId(projectId);
    }
    
    /**
     * 删除整合记录
     */
    public void deleteIntegration(Integer integrationId) {
        moduleIntegrationRepository.deleteById(integrationId);
    }
    
    /**
     * 生成整合内容
     */
    private String generateIntegrationContent(List<Module> modules) {
        StringBuilder content = new StringBuilder();
        content.append("# 项目模块整合报告\n\n");
        content.append("## 整合概述\n");
        content.append("- 整合时间: ").append(LocalDateTime.now().toString()).append("\n");
        content.append("- 整合模块数: ").append(modules.size()).append("\n");
        content.append("- 整合状态: 草稿\n\n");
        
        content.append("## 模块详情\n\n");
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            content.append("### ").append(i + 1).append(". ").append(module.getModuleName()).append("\n\n");
            content.append("**负责人**: ").append(module.getResponsibleStudentId() != null ? 
                "学生ID: " + module.getResponsibleStudentId() : "未分配").append("\n\n");
            content.append("**创建时间**: ").append(module.getCreatedAt() != null ? 
                module.getCreatedAt().toString() : "未知").append("\n\n");
            
            // 这里可以添加模块的具体内容，如果有的话
            content.append("**模块内容**: \n");
            content.append("```\n");
            content.append("[模块内容将在此处显示]\n");
            content.append("```\n\n");
            
            content.append("---\n\n");
        }
        
        content.append("## 整合总结\n\n");
        content.append("### 模块协作关系\n");
        content.append("- 各模块之间的依赖关系\n");
        content.append("- 数据流向和接口设计\n");
        content.append("- 共同的技术栈和规范\n\n");
        
        content.append("### 项目整体架构\n");
        content.append("- 系统架构图\n");
        content.append("- 模块交互图\n");
        content.append("- 数据流图\n\n");
        
        content.append("### 下一步计划\n");
        content.append("- [ ] 模块间接口对接\n");
        content.append("- [ ] 集成测试\n");
        content.append("- [ ] 性能优化\n");
        content.append("- [ ] 部署准备\n\n");
        
        return content.toString();
    }
    
    /**
     * 获取下一个版本号
     */
    private Integer getNextVersion(Integer projectId) {
        List<ModuleIntegration> existingIntegrations = moduleIntegrationRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        if (existingIntegrations.isEmpty()) {
            return 1;
        }
        return existingIntegrations.get(0).getVersion() + 1;
    }
}
