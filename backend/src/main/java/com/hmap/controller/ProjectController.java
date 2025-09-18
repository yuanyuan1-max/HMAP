package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.ProjectDTO;
import com.hmap.entity.Project;
import com.hmap.service.ProjectService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 项目控制器
 */
@RestController
@RequestMapping("/projects")
@CrossOrigin(origins = "*")
public class ProjectController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * 创建项目
     */
    @PostMapping
    public ApiResponse<Project> createProject(@Valid @RequestBody Project project) {
        try {
            Project createdProject = projectService.createProject(project);
            return ApiResponse.success("项目创建成功", createdProject);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取项目
     */
    @GetMapping("/{id}")
    public ApiResponse<ProjectDTO> getProjectById(@PathVariable Integer id) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!projectService.canViewProject(id, currentUserId)) {
                return ApiResponse.error("权限不足，无法查看该项目");
            }
            
            Optional<Project> project = projectService.getProjectById(id);
            if (project.isPresent()) {
                ProjectDTO projectDTO = EntityToDTOConverter.convertToProjectDTO(project.get());
                return ApiResponse.success("获取项目信息成功", projectDTO);
            } else {
                return ApiResponse.error("项目不存在");
            }
        } catch (Exception e) {
            logger.error("获取项目详情失败", e);
            return ApiResponse.error("获取项目详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户有权限访问的项目
     */
    @GetMapping
    public ApiResponse<List<ProjectDTO>> getAllProjects() {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 获取用户有权限访问的项目
            List<Project> projects = projectService.getProjectsByUserId(currentUserId);
            List<ProjectDTO> projectDTOs = projects.stream()
                .map(EntityToDTOConverter::convertToProjectDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取项目列表成功", projectDTOs);
        } catch (Exception e) {
            logger.error("获取项目列表失败", e);
            return ApiResponse.error("获取项目列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新项目信息
     */
    @PutMapping("/{id}")
    public ApiResponse<ProjectDTO> updateProject(@PathVariable Integer id, @Valid @RequestBody Project project) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!projectService.canManageProject(id, currentUserId)) {
                return ApiResponse.error("权限不足，无法修改该项目");
            }
            
            project.setId(id);
            Project updatedProject = projectService.updateProject(project);
            ProjectDTO projectDTO = EntityToDTOConverter.convertToProjectDTO(updatedProject);
            return ApiResponse.success("项目信息更新成功", projectDTO);
        } catch (Exception e) {
            logger.error("更新项目失败", e);
            return ApiResponse.error("更新项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除项目
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Integer id) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!projectService.canManageProject(id, currentUserId)) {
                return ApiResponse.error("权限不足，无法删除该项目");
            }
            
            projectService.deleteProject(id);
            return ApiResponse.success("项目删除成功", null);
        } catch (Exception e) {
            logger.error("删除项目失败", e);
            return ApiResponse.error("删除项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据团队ID获取项目列表
     */
    @GetMapping("/team/{teamId}")
    public ApiResponse<List<ProjectDTO>> getProjectsByTeamId(@PathVariable Integer teamId) {
        try {
            List<Project> projects = projectService.getProjectsByTeamId(teamId);
            List<ProjectDTO> projectDTOs = projects.stream()
                .map(EntityToDTOConverter::convertToProjectDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取团队项目成功", projectDTOs);
        } catch (Exception e) {
            logger.error("获取团队项目失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据比赛类型获取项目列表
     */
    @GetMapping("/competition/{competitionType}")
    public ApiResponse<List<Project>> getProjectsByCompetitionType(@PathVariable String competitionType) {
        try {
            List<Project> projects = projectService.getProjectsByCompetitionType(competitionType);
            return ApiResponse.success("获取比赛项目成功", projects);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取项目列表
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<Project>> getProjectsByStudentId(@PathVariable Integer studentId) {
        try {
            List<Project> projects = projectService.getProjectsByStudentId(studentId);
            return ApiResponse.success("获取学生项目成功", projects);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID获取项目列表
     */
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<Project>> getProjectsByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Project> projects = projectService.getProjectsByTeacherId(teacherId);
            return ApiResponse.success("获取教师可查看项目成功", projects);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据项目名称搜索项目
     */
    @GetMapping("/search")
    public ApiResponse<List<Project>> searchProjectsByName(@RequestParam String projectName) {
        try {
            List<Project> projects = projectService.searchProjectsByName(projectName);
            return ApiResponse.success("搜索项目成功", projects);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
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
}
