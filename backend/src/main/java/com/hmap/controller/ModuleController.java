package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.ModuleDTO;
import com.hmap.dto.ModuleContentDTO;
import com.hmap.entity.Module;
import com.hmap.service.ModuleService;
import com.hmap.service.TeamService;
import com.hmap.service.ProjectService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 模块控制器
 */
@RestController
@RequestMapping("/modules")
@CrossOrigin(origins = "*")
public class ModuleController {
    
    private static final Logger logger = LoggerFactory.getLogger(ModuleController.class);
    
    @Autowired
    private ModuleService moduleService;
    
    @Autowired
    private TeamService teamService;
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * 创建模块
     */
    @PostMapping
    public ApiResponse<ModuleDTO> createModule(@Valid @RequestBody Module module) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有CEO可以创建模块
            // 需要通过projectId获取teamId
            Integer teamId = getTeamIdByProjectId(module.getProjectId());
            if (teamId == null) {
                return ApiResponse.error("项目不存在");
            }
            
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以创建模块");
            }
            
            Module createdModule = moduleService.createModule(module);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(createdModule);
            return ApiResponse.success("模块创建成功", moduleDTO);
        } catch (Exception e) {
            logger.error("创建模块失败", e);
            return ApiResponse.error("创建模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取模块
     */
    @GetMapping("/{id}")
    public ApiResponse<ModuleDTO> getModuleById(@PathVariable Integer id) {
        try {
            Optional<Module> module = moduleService.getModuleById(id);
            if (module.isPresent()) {
                ModuleDTO moduleDTO = moduleService.convertToModuleDTOWithDetails(module.get());
                return ApiResponse.success("获取模块信息成功", moduleDTO);
            } else {
                return ApiResponse.error("模块不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取所有模块（根据用户权限过滤）
     */
    @GetMapping
    public ApiResponse<List<ModuleDTO>> getAllModules() {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 根据用户类型获取可访问的模块
            String userType = getCurrentUserType();
            List<Module> modules;
            
            if ("student".equals(userType)) {
                // 学生只能看到自己团队相关的模块
                modules = moduleService.getModulesByStudentId(currentUserId);
            } else if ("teacher".equals(userType)) {
                // 教师只能看到自己指导的团队相关的模块
                modules = moduleService.getModulesByTeacherId(currentUserId);
            } else {
                return ApiResponse.error("用户类型不支持");
            }
            
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取模块列表成功", moduleDTOs);
        } catch (Exception e) {
            logger.error("获取模块列表失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新模块信息
     */
    @PutMapping("/{id}")
    public ApiResponse<ModuleDTO> updateModule(@PathVariable Integer id, @Valid @RequestBody Module module) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有模块负责人可以更新自己的模块，但CEO可以分配模块负责人
            // 首先获取原模块信息
            Optional<Module> existingModuleOpt = moduleService.getModuleById(id);
            if (!existingModuleOpt.isPresent()) {
                return ApiResponse.error("模块不存在");
            }
            
            Module existingModule = existingModuleOpt.get();
            
            // 检查是否为模块负责人
            if (!existingModule.getResponsibleStudentId().equals(currentUserId)) {
                // 如果不是模块负责人，检查是否为CEO（可以分配模块负责人）
                Integer teamId = getTeamIdByProjectId(existingModule.getProjectId());
                if (teamId == null || !teamService.canManageTeam(teamId, currentUserId)) {
                    return ApiResponse.error("权限不足，只有模块负责人可以更新模块");
                }
            }
            
            module.setId(id);
            Module updatedModule = moduleService.updateModule(module);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(updatedModule);
            return ApiResponse.success("模块信息更新成功", moduleDTO);
        } catch (Exception e) {
            logger.error("更新模块失败", e);
            return ApiResponse.error("更新模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除模块
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteModule(@PathVariable Integer id) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 获取模块信息以检查权限
            Optional<Module> moduleOpt = moduleService.getModuleById(id);
            if (!moduleOpt.isPresent()) {
                return ApiResponse.error("模块不存在");
            }
            
            Module module = moduleOpt.get();
            Integer teamId = getTeamIdByProjectId(module.getProjectId());
            if (teamId == null) {
                return ApiResponse.error("项目不存在");
            }
            
            // 检查权限：只有模块负责人可以删除自己的模块
            if (!module.getResponsibleStudentId().equals(currentUserId)) {
                return ApiResponse.error("权限不足，只有模块负责人可以删除模块");
            }
            
            moduleService.deleteModule(id);
            return ApiResponse.success("模块删除成功", null);
        } catch (Exception e) {
            logger.error("删除模块失败", e);
            return ApiResponse.error("删除模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据项目ID获取模块列表
     */
    @GetMapping("/project/{projectId}")
    public ApiResponse<List<ModuleDTO>> getModulesByProjectId(@PathVariable Integer projectId) {
        try {
            List<Module> modules = moduleService.getModulesByProjectId(projectId);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取项目模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据负责学生ID获取模块列表
     */
    @GetMapping("/responsible/{studentId}")
    public ApiResponse<List<ModuleDTO>> getModulesByResponsibleStudentId(@PathVariable Integer studentId) {
        try {
            List<Module> modules = moduleService.getModulesByResponsibleStudentId(studentId);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生负责模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取模块列表（通过团队关系）
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<ModuleDTO>> getModulesByStudentId(@PathVariable Integer studentId) {
        try {
            List<Module> modules = moduleService.getModulesByStudentId(studentId);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生可查看模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID获取模块列表（通过团队关系）
     */
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<ModuleDTO>> getModulesByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Module> modules = moduleService.getModulesByTeacherId(teacherId);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师可查看模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据团队ID获取模块列表
     */
    @GetMapping("/team/{teamId}")
    public ApiResponse<List<ModuleDTO>> getModulesByTeamId(@PathVariable Integer teamId) {
        try {
            List<Module> modules = moduleService.getModulesByTeamId(teamId);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取团队模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据模块名称搜索模块
     */
    @GetMapping("/search")
    public ApiResponse<List<ModuleDTO>> searchModulesByName(@RequestParam String moduleName) {
        try {
            List<Module> modules = moduleService.searchModulesByName(moduleName);
            List<ModuleDTO> moduleDTOs = modules.stream()
                .map(EntityToDTOConverter::convertToModuleDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("搜索模块成功", moduleDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 分配模块给学生
     */
    @PostMapping("/{moduleId}/assign/{studentId}")
    public ApiResponse<ModuleDTO> assignModuleToStudent(@PathVariable Integer moduleId,
                                                   @PathVariable Integer studentId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 获取模块信息以检查权限
            Optional<Module> moduleOpt = moduleService.getModuleById(moduleId);
            if (!moduleOpt.isPresent()) {
                return ApiResponse.error("模块不存在");
            }
            
            Module module = moduleOpt.get();
            Integer teamId = getTeamIdByProjectId(module.getProjectId());
            if (teamId == null) {
                return ApiResponse.error("项目不存在");
            }
            
            // 检查权限：只有CEO可以分配模块
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以分配模块");
            }
            
            Module assignedModule = moduleService.assignModuleToStudent(moduleId, studentId);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(assignedModule);
            return ApiResponse.success("模块分配成功", moduleDTO);
        } catch (Exception e) {
            logger.error("分配模块失败", e);
            return ApiResponse.error("分配模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消模块分配
     */
    @PostMapping("/{moduleId}/unassign")
    public ApiResponse<ModuleDTO> unassignModule(@PathVariable Integer moduleId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 获取模块信息以检查权限
            Optional<Module> moduleOpt = moduleService.getModuleById(moduleId);
            if (!moduleOpt.isPresent()) {
                return ApiResponse.error("模块不存在");
            }
            
            Module module = moduleOpt.get();
            Integer teamId = getTeamIdByProjectId(module.getProjectId());
            if (teamId == null) {
                return ApiResponse.error("项目不存在");
            }
            
            // 检查权限：只有CEO可以取消模块分配
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以取消模块分配");
            }
            
            Module unassignedModule = moduleService.unassignModule(moduleId);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(unassignedModule);
            return ApiResponse.success("模块分配取消成功", moduleDTO);
        } catch (Exception e) {
            logger.error("取消模块分配失败", e);
            return ApiResponse.error("取消模块分配失败: " + e.getMessage());
        }
    }
    
    /**
     * 通过项目ID获取团队ID
     */
    private Integer getTeamIdByProjectId(Integer projectId) {
        try {
            return projectService.getProjectById(projectId)
                    .map(project -> project.getTeamId())
                    .orElse(null);
        } catch (Exception e) {
            logger.error("获取项目团队ID失败", e);
            return null;
        }
    }
    
    /**
     * 获取当前用户ID
     */
    private Integer getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
                return null;
            }
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            
            // 解析用户名格式：USERTYPE_USERID
            if (username.contains("_")) {
                String[] parts = username.split("_");
                if (parts.length == 2) {
                    return Integer.parseInt(parts[1]);
                }
            }
            
            return null;
        } catch (Exception e) {
            logger.error("获取当前用户ID失败", e);
            return null;
        }
    }
    
    private String getCurrentUserType() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
                return null;
            }
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            
            // 解析用户名格式：USERTYPE_USERID
            if (username.contains("_")) {
                String[] parts = username.split("_");
                if (parts.length == 2) {
                    return parts[0].toLowerCase();
                }
            }
            
            return null;
        } catch (Exception e) {
            logger.error("获取当前用户类型失败", e);
            return null;
        }
    }
    
    /**
     * 为模块生成模板
     */
    @PostMapping("/{moduleId}/generate-template")
    public ApiResponse<ModuleDTO> generateTemplate(@PathVariable Integer moduleId, @RequestParam String role) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ApiResponse.error("无权限访问该模块");
            }
            
            Module module = moduleService.generateTemplateForModule(moduleId, role);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(module);
            return ApiResponse.success(moduleDTO);
        } catch (Exception e) {
            logger.error("生成模板失败", e);
            return ApiResponse.error("生成模板失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新模块内容（在线编辑）
     */
    @PutMapping("/{moduleId}/content")
    public ApiResponse<ModuleDTO> updateModuleContent(@PathVariable Integer moduleId, @RequestBody Map<String, Object> contentData) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ApiResponse.error("无权限访问该模块");
            }
            
            String content = (String) contentData.get("content");
            String title = (String) contentData.get("title");
            String role = (String) contentData.get("role");
            Boolean isDraft = (Boolean) contentData.get("isDraft");
            
            Module module = moduleService.updateModuleContent(moduleId, content, title, role, isDraft);
            ModuleDTO moduleDTO = EntityToDTOConverter.convertToModuleDTO(module);
            return ApiResponse.success(moduleDTO);
        } catch (Exception e) {
            logger.error("更新模块内容失败", e);
            return ApiResponse.error("更新模块内容失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模块内容
     */
    @GetMapping("/{moduleId}/content")
    public ApiResponse<ModuleContentDTO> getModuleContent(@PathVariable Integer moduleId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ApiResponse.error("无权限访问该模块");
            }
            
            ModuleContentDTO content = moduleService.getModuleContentDTO(moduleId);
            return ApiResponse.success(content);
        } catch (Exception e) {
            logger.error("获取模块内容失败", e);
            return ApiResponse.error("获取模块内容失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查模块是否已生成模板
     */
    @GetMapping("/{moduleId}/template-status")
    public ApiResponse<Boolean> getTemplateStatus(@PathVariable Integer moduleId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ApiResponse.error("无权限访问该模块");
            }
            
            boolean isGenerated = moduleService.isTemplateGenerated(moduleId);
            return ApiResponse.success(isGenerated);
        } catch (Exception e) {
            logger.error("获取模板状态失败", e);
            return ApiResponse.error("获取模板状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模块文档列表
     */
    @GetMapping("/{moduleId}/documents")
    public ApiResponse<List<ModuleContentDTO>> getModuleDocuments(@PathVariable Integer moduleId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ApiResponse.error("无权限访问该模块");
            }
            
            List<ModuleContentDTO> documents = moduleService.getModuleDocuments(moduleId, currentUserId);
            return ApiResponse.success(documents);
        } catch (Exception e) {
            logger.error("获取模块文档列表失败", e);
            return ApiResponse.error("获取模块文档列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 下载模块内容
     */
    @GetMapping("/{moduleId}/content/download")
    public ResponseEntity<byte[]> downloadModuleContent(@PathVariable Integer moduleId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(401).body("用户未登录".getBytes());
            }
            
            // 检查权限
            if (!moduleService.hasStudentAccessToModule(currentUserId, moduleId) && 
                !moduleService.hasTeacherAccessToModule(currentUserId, moduleId)) {
                return ResponseEntity.status(403).body("无权限访问该模块".getBytes());
            }
            
            ModuleContentDTO content = moduleService.getModuleContentDTO(moduleId);
            if (content == null || content.getContent() == null) {
                return ResponseEntity.status(404).body("模块内容不存在".getBytes());
            }
            
            String fileName = (content.getTitle() != null ? content.getTitle() : "模块内容") + ".md";
            byte[] contentBytes = content.getContent().getBytes("UTF-8");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setContentLength(contentBytes.length);
            
            return new ResponseEntity<>(contentBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("下载模块内容失败", e);
            return ResponseEntity.status(500).body("下载失败".getBytes());
        }
    }
}
