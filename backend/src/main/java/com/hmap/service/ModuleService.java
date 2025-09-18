package com.hmap.service;

import com.hmap.entity.Module;
import com.hmap.entity.Project;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;
import com.hmap.entity.ProjectFile;
import com.hmap.entity.ModuleTemplate;
import com.hmap.dto.ModuleDTO;
import com.hmap.dto.ModuleContentDTO;
import com.hmap.repository.ModuleRepository;
import com.hmap.repository.ProjectRepository;
import com.hmap.repository.StudentRepository;
import com.hmap.repository.TeacherRepository;
import com.hmap.repository.ProjectFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 模块服务类
 */
@Service
@Transactional
public class ModuleService {
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private ProjectFileRepository projectFileRepository;
    
    @Autowired
    private ModuleTemplateService moduleTemplateService;
    
    /**
     * 创建模块
     */
    public Module createModule(Module module) {
        // 检查项目是否存在
        if (!projectRepository.existsById(module.getProjectId())) {
            throw new RuntimeException("项目不存在");
        }
        
        // 检查模块名称在项目中是否已存在
        if (moduleRepository.existsByModuleNameAndProjectId(module.getModuleName(), module.getProjectId())) {
            throw new RuntimeException("该项目中已存在同名模块");
        }
        
        // 如果指定了负责学生，检查学生是否存在
        if (module.getResponsibleStudentId() != null && 
            !studentRepository.existsById(module.getResponsibleStudentId())) {
            throw new RuntimeException("负责学生不存在");
        }
        
        return moduleRepository.save(module);
    }
    
    /**
     * 根据ID获取模块
     */
    public Optional<Module> getModuleById(Integer id) {
        return moduleRepository.findById(id);
    }
    
    /**
     * 获取所有模块
     */
    public List<Module> getAllModules() {
        return moduleRepository.findAll();
    }
    
    /**
     * 更新模块信息
     */
    public Module updateModule(Module module) {
        if (!moduleRepository.existsById(module.getId())) {
            throw new RuntimeException("模块不存在");
        }
        
        // 如果指定了负责学生，检查学生是否存在
        if (module.getResponsibleStudentId() != null && 
            !studentRepository.existsById(module.getResponsibleStudentId())) {
            throw new RuntimeException("负责学生不存在");
        }
        
        return moduleRepository.save(module);
    }
    
    /**
     * 删除模块
     */
    public void deleteModule(Integer id) {
        if (!moduleRepository.existsById(id)) {
            throw new RuntimeException("模块不存在");
        }
        
        // 先删除该模块下的所有文件
        List<ProjectFile> files = projectFileRepository.findByModuleId(id);
        for (ProjectFile file : files) {
            // 删除物理文件
            java.io.File physicalFile = new java.io.File(file.getFilePath());
            if (physicalFile.exists()) {
                physicalFile.delete();
            }
            // 删除数据库记录
            projectFileRepository.deleteById(file.getId());
        }
        
        // 然后删除模块
        moduleRepository.deleteById(id);
    }
    
    /**
     * 根据项目ID获取模块列表
     */
    public List<Module> getModulesByProjectId(Integer projectId) {
        return moduleRepository.findByProjectId(projectId);
    }
    
    /**
     * 根据负责学生ID获取模块列表
     */
    public List<Module> getModulesByResponsibleStudentId(Integer studentId) {
        return moduleRepository.findByResponsibleStudentId(studentId);
    }
    
    /**
     * 根据学生ID获取模块列表（通过团队关系）
     */
    public List<Module> getModulesByStudentId(Integer studentId) {
        return moduleRepository.findByStudentId(studentId);
    }
    
    /**
     * 根据教师ID获取模块列表（通过团队关系）
     */
    public List<Module> getModulesByTeacherId(Integer teacherId) {
        return moduleRepository.findByTeacherId(teacherId);
    }
    
    /**
     * 根据模块名称搜索模块
     */
    public List<Module> searchModulesByName(String moduleName) {
        return moduleRepository.findByModuleNameContaining(moduleName);
    }
    
    /**
     * 分配模块给学生
     */
    public Module assignModuleToStudent(Integer moduleId, Integer studentId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            throw new RuntimeException("模块不存在");
        }
        
        if (!studentRepository.existsById(studentId)) {
            throw new RuntimeException("学生不存在");
        }
        
        Module module = moduleOpt.get();
        module.setResponsibleStudentId(studentId);
        
        return moduleRepository.save(module);
    }
    
    /**
     * 取消模块分配
     */
    public Module unassignModule(Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            throw new RuntimeException("模块不存在");
        }
        
        Module module = moduleOpt.get();
        module.setResponsibleStudentId(null);
        
        return moduleRepository.save(module);
    }
    
    /**
     * 检查学生是否有权限访问模块
     */
    public boolean hasStudentAccessToModule(Integer studentId, Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            return false;
        }
        
        List<Module> studentModules = moduleRepository.findByStudentId(studentId);
        
        return studentModules.stream()
                .anyMatch(m -> m.getId().equals(moduleId));
    }
    
    /**
     * 检查教师是否有权限访问模块
     */
    public boolean hasTeacherAccessToModule(Integer teacherId, Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            return false;
        }
        
        List<Module> teacherModules = moduleRepository.findByTeacherId(teacherId);
        
        return teacherModules.stream()
                .anyMatch(m -> m.getId().equals(moduleId));
    }
    
    /**
     * 根据团队ID获取模块列表
     */
    public List<Module> getModulesByTeamId(Integer teamId) {
        return moduleRepository.findByTeamId(teamId);
    }
    
    /**
     * 为模块生成模板内容
     */
    public Module generateTemplateForModule(Integer moduleId, String role) {
        System.out.println("开始为模块 " + moduleId + " 生成模板，角色: " + role);
        
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            System.out.println("模块不存在: " + moduleId);
            throw new RuntimeException("模块不存在");
        }
        
        Module module = moduleOpt.get();
        System.out.println("找到模块: " + module.getModuleName() + ", 是否已生成模板: " + module.getIsTemplateGenerated());
        
        // 如果已经生成过模板，直接返回
        if (module.getIsTemplateGenerated()) {
            System.out.println("模块已生成模板，直接返回");
            return module;
        }
        
        // 获取角色的默认模板
        System.out.println("获取角色模板...");
        ModuleTemplate template = moduleTemplateService.getDefaultTemplateByRole(role);
        if (template != null) {
            System.out.println("找到模板: " + template.getTemplateName() + ", 内容长度: " + template.getTemplateContent().length());
            
            module.setModuleContent(template.getTemplateContent());
            module.setRole(role);
            module.setTemplateId(template.getId());
            module.setIsTemplateGenerated(true);
            
            System.out.println("准备保存模块...");
            Module savedModule = moduleRepository.save(module);
            System.out.println("模块保存成功: " + savedModule.getId());
            return savedModule;
        } else {
            System.out.println("未找到角色模板: " + role);
            throw new RuntimeException("未找到该角色的默认模板");
        }
    }
    
    /**
     * 更新模块内容（在线编辑）
     */
    public Module updateModuleContent(Integer moduleId, String content, String title, String role, Boolean isDraft) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            throw new RuntimeException("模块不存在");
        }
        
        Module module = moduleOpt.get();
        module.setModuleContent(content);
        
        // 如果提供了标题，可以存储在其他字段中，或者创建一个新的文档记录
        // 这里我们简化处理，将标题和角色信息存储在模块的description字段中
        if (title != null && !title.trim().isEmpty()) {
            String description = module.getDescription() != null ? module.getDescription() : "";
            if (!description.contains("标题:")) {
                description += (description.isEmpty() ? "" : "\n") + "标题:" + title;
            }
            if (role != null && !role.trim().isEmpty()) {
                description += "\n角色:" + role;
            }
            module.setDescription(description);
        }
        
        return moduleRepository.save(module);
    }
    
    /**
     * 更新模块内容（兼容旧版本）
     */
    public Module updateModuleContent(Integer moduleId, String content) {
        return updateModuleContent(moduleId, content, null, null, false);
    }
    
    /**
     * 获取模块内容
     */
    public String getModuleContent(Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            throw new RuntimeException("模块不存在");
        }
        
        Module module = moduleOpt.get();
        return module.getModuleContent();
    }
    
    /**
     * 获取模块内容DTO
     */
    public ModuleContentDTO getModuleContentDTO(Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            return null;
        }
        
        Module module = moduleOpt.get();
        ModuleContentDTO dto = new ModuleContentDTO();
        dto.setId(module.getId());
        dto.setContent(module.getModuleContent());
        dto.setRole(module.getRole() != null ? module.getRole() : "");
        dto.setCreatedAt(module.getCreatedAt());
        dto.setUpdatedAt(module.getUpdatedAt());
        
        // 从description中解析标题
        if (module.getDescription() != null) {
            String[] lines = module.getDescription().split("\n");
            for (String line : lines) {
                if (line.startsWith("标题:")) {
                    dto.setTitle(line.substring(3).trim());
                    break;
                }
            }
        }
        
        // 设置作者信息
        if (module.getResponsibleStudentId() != null) {
            dto.setAuthorId(module.getResponsibleStudentId());
            // 这里可以添加获取作者姓名的逻辑
            dto.setAuthorName("作者");
        }
        
        return dto;
    }
    
    /**
     * 获取模块文档列表
     */
    public List<ModuleContentDTO> getModuleDocuments(Integer moduleId, Integer currentUserId) {
        // 这里简化实现，实际项目中可能需要创建单独的文档表
        List<ModuleContentDTO> documents = new ArrayList<>();
        
        ModuleContentDTO mainContent = getModuleContentDTO(moduleId);
        if (mainContent != null && mainContent.getContent() != null && !mainContent.getContent().trim().isEmpty()) {
            documents.add(mainContent);
        }
        
        return documents;
    }
    
    /**
     * 检查模块是否已生成模板
     */
    public boolean isTemplateGenerated(Integer moduleId) {
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            return false;
        }
        
        return moduleOpt.get().getIsTemplateGenerated();
    }
    
    /**
     * 将Module实体转换为ModuleDTO（包含详细信息）
     */
    public ModuleDTO convertToModuleDTOWithDetails(Module module) {
        if (module == null) {
            return null;
        }
        
        ModuleDTO dto = new ModuleDTO();
        dto.setId(module.getId());
        dto.setModuleName(module.getModuleName());
        dto.setProjectId(module.getProjectId());
        dto.setResponsibleStudentId(module.getResponsibleStudentId());
        dto.setCreatedAt(module.getCreatedAt());
        dto.setCommentCount(module.getComments() != null ? module.getComments().size() : 0);
        
        // 获取项目名称
        if (module.getProjectId() != null) {
            Optional<Project> projectOpt = projectRepository.findById(module.getProjectId());
            if (projectOpt.isPresent()) {
                dto.setProjectName(projectOpt.get().getProjectName());
            }
        }
        
        // 获取负责人学生信息
        if (module.getResponsibleStudentId() != null) {
            Optional<Student> studentOpt = studentRepository.findById(module.getResponsibleStudentId());
            if (studentOpt.isPresent()) {
                Student student = studentOpt.get();
                dto.setResponsibleStudentName(student.getRealName());
                dto.setResponsibleStudentAvatar(student.getAvatar());
            }
        }
        
        return dto;
    }
}
