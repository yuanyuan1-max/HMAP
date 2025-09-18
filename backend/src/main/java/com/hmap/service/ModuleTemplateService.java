package com.hmap.service;

import com.hmap.entity.ModuleTemplate;
import com.hmap.repository.ModuleTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 模块模板服务类
 */
@Service
@Transactional
public class ModuleTemplateService {
    
    @Autowired
    private ModuleTemplateRepository moduleTemplateRepository;
    
    /**
     * 获取角色的默认模板
     */
    public ModuleTemplate getDefaultTemplateByRole(String role) {
        System.out.println("查找角色模板: " + role);
        List<ModuleTemplate> templates = moduleTemplateRepository.findByRoleAndIsActiveTrueOrderByCreatedAtDesc(role);
        System.out.println("找到模板数量: " + templates.size());
        if (!templates.isEmpty()) {
            ModuleTemplate template = templates.get(0);
            System.out.println("返回模板: " + template.getTemplateName() + ", 角色: " + template.getRole());
            return template; // 返回最新的模板
        }
        System.out.println("未找到角色模板: " + role);
        return null;
    }
    
    /**
     * 获取所有启用的模板
     */
    public List<ModuleTemplate> getAllActiveTemplates() {
        return moduleTemplateRepository.findByIsActiveTrueOrderByRoleAscCreatedAtDesc();
    }
    
    /**
     * 根据角色获取模板列表
     */
    public List<ModuleTemplate> getTemplatesByRole(String role) {
        return moduleTemplateRepository.findByRoleAndIsActiveTrueOrderByCreatedAtDesc(role);
    }
    
    /**
     * 创建或更新模板
     */
    public ModuleTemplate saveTemplate(ModuleTemplate template) {
        return moduleTemplateRepository.save(template);
    }
    
    /**
     * 删除模板（软删除）
     */
    public void deleteTemplate(Integer templateId) {
        Optional<ModuleTemplate> templateOpt = moduleTemplateRepository.findById(templateId);
        if (templateOpt.isPresent()) {
            ModuleTemplate template = templateOpt.get();
            template.setIsActive(false);
            template.setUpdatedAt(LocalDateTime.now());
            moduleTemplateRepository.save(template);
        }
    }
    
    
}
