package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.TeamDTO;
import com.hmap.dto.StudentDTO;
import com.hmap.dto.TeacherDTO;
import com.hmap.util.EntityToDTOConverter;
import com.hmap.dto.InviteCodeRequest;
import com.hmap.dto.InviteCodeResponse;
import com.hmap.dto.CreateTeamRequest;
import com.hmap.dto.TransferRoleRequest;
import com.hmap.entity.Team;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;
import com.hmap.entity.TeamMember;
import com.hmap.service.TeamService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.validation.Valid;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 团队控制器
 */
@RestController
@RequestMapping("/teams")
@CrossOrigin(origins = "*")
public class TeamController {
    private static final Logger logger = LoggerFactory.getLogger(TeamController.class);
    
    @Autowired
    private TeamService teamService;
    
    /**
     * 创建团队
     */
    @PostMapping
    public ApiResponse<TeamDTO> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        try {
            // 验证用户登录状态
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 验证用户类型 - 只有学生能创建团队
            String userType = getCurrentUserType();
            if (!"STUDENT".equals(userType)) {
                return ApiResponse.error("只有学生可以创建团队");
            }
            
            // 验证创建者ID是否与当前用户ID一致
            if (!currentUserId.equals(request.getCreatorStudentId())) {
                return ApiResponse.error("创建者ID与当前用户不匹配");
            }
            
            // 创建Team实体
            Team team = new Team();
            team.setTeamName(request.getTeamName());
            
            // 调用Service创建团队
            Team createdTeam = teamService.createTeam(team, request.getCreatorStudentId(), request.getTeacherId());
            
            // 转换为DTO返回
            TeamDTO teamDTO = EntityToDTOConverter.convertToTeamDTO(createdTeam);
            return ApiResponse.success("团队创建成功", teamDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取团队
     */
    @GetMapping("/{id}")
    public ApiResponse<TeamDTO> getTeamById(@PathVariable Integer id) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查查看权限
            if (!teamService.canViewTeam(id, currentUserId)) {
                return ApiResponse.error("权限不足，无法查看该团队");
            }
            
            Optional<Team> team = teamService.getTeamById(id);
            if (team.isPresent()) {
                TeamDTO teamDTO = EntityToDTOConverter.convertToTeamDTO(team.get());
                return ApiResponse.success("获取团队信息成功", teamDTO);
            } else {
                return ApiResponse.error("团队不存在");
            }
        } catch (Exception e) {
            logger.error("获取团队详情失败", e);
            return ApiResponse.error("获取团队详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有团队（管理员用）
     */
    @GetMapping
    public ApiResponse<List<TeamDTO>> getAllTeams() {
        try {
            List<Team> teams = teamService.getAllTeams();
            
            // 转换为DTO避免循环引用
            List<TeamDTO> teamDTOs = teams.stream()
                .map(EntityToDTOConverter::convertToTeamDTO)
                .collect(Collectors.toList());
            logger.info("teamDTOs: {}", teamDTOs);

            return ApiResponse.success("获取团队列表成功", teamDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的团队（创建的和参加的）
     */
    @GetMapping("/my-teams")
    public ApiResponse<List<TeamDTO>> getMyTeams() {
        try {
            // 从JWT token中获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            String userType = getCurrentUserType();
            logger.info("获取用户 {} 的团队，用户类型: {}", currentUserId, userType);
            
            List<Team> teams;
            if ("STUDENT".equals(userType)) {
                // 学生：获取创建的和参加的团队
                teams = teamService.getTeamsByStudentId(currentUserId);
            } else if ("TEACHER".equals(userType)) {
                // 教师：获取指导的团队
                teams = teamService.getTeamsByTeacherId(currentUserId);
            } else {
                // 其他情况返回空列表
                teams = new ArrayList<>();
            }
            
            logger.info("找到 {} 个团队", teams.size());
            
            // 转换为DTO避免循环引用
            List<TeamDTO> teamDTOs = teams.stream()
                .map(EntityToDTOConverter::convertToTeamDTO)
                .collect(Collectors.toList());
            
            return ApiResponse.success("获取我的团队成功", teamDTOs);
        } catch (Exception e) {
            logger.error("获取我的团队失败", e);
            return ApiResponse.error("获取我的团队失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新团队信息
     */
    @PutMapping("/{id}")
    public ApiResponse<TeamDTO> updateTeam(@PathVariable Integer id, @Valid @RequestBody Team team) {
        try {
            team.setId(id);
            Team updatedTeam = teamService.updateTeam(team);
            TeamDTO teamDTO = EntityToDTOConverter.convertToTeamDTO(updatedTeam);
            return ApiResponse.success("团队信息更新成功", teamDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除团队
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTeam(@PathVariable Integer id) {
        try {
            teamService.deleteTeam(id);
            return ApiResponse.success("团队删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 添加学生到团队
     */
    @PostMapping("/{teamId}/students/{studentId}")
    public ApiResponse<Void> addStudentToTeam(@PathVariable Integer teamId,
                                            @PathVariable Integer studentId,
                                            @RequestParam String role) {
        try {
            teamService.addStudentToTeam(teamId, studentId, role);
            return ApiResponse.success("添加学生到团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 从团队中移除学生
     */
    @DeleteMapping("/{teamId}/students/{studentId}")
    public ApiResponse<Void> removeStudentFromTeam(@PathVariable Integer teamId,
                                                 @PathVariable Integer studentId) {
        try {
            teamService.removeStudentFromTeam(teamId, studentId);
            return ApiResponse.success("从团队中移除学生成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 添加教师到团队
     */
    @PostMapping("/{teamId}/teachers/{teacherId}")
    public ApiResponse<Void> addTeacherToTeam(@PathVariable Integer teamId,
                                            @PathVariable Integer teacherId) {
        try {
            teamService.addTeacherToTeam(teamId, teacherId);
            return ApiResponse.success("添加教师到团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 从团队中移除教师
     */
    @DeleteMapping("/{teamId}/teachers/{teacherId}")
    public ApiResponse<Void> removeTeacherFromTeam(@PathVariable Integer teamId,
                                                 @PathVariable Integer teacherId) {
        try {
            teamService.removeTeacherFromTeam(teamId, teacherId);
            return ApiResponse.success("从团队中移除教师成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取团队的所有学生
     */
    @GetMapping("/{teamId}/students")
    public ApiResponse<List<StudentDTO>> getTeamStudents(@PathVariable Integer teamId) {
        try {
            logger.info("获取团队 {} 的学生", teamId);
            List<StudentDTO> studentDTOs = teamService.getTeamStudentsWithRoles(teamId);
            logger.info("找到 {} 个学生", studentDTOs.size());
            
            return ApiResponse.success("获取团队成员成功", studentDTOs);
        } catch (Exception e) {
            logger.error("获取团队成员失败", e);
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取团队的所有教师
     */
    @GetMapping("/{teamId}/teachers")
    public ApiResponse<List<TeacherDTO>> getTeamTeachers(@PathVariable Integer teamId) {
        try {
            List<Teacher> teachers = teamService.getTeamTeachers(teamId);
            
            // 转换为DTO避免循环引用
            List<TeacherDTO> teacherDTOs = teachers.stream()
                .map(EntityToDTOConverter::convertToTeacherDTO)
                .collect(Collectors.toList());
            
            return ApiResponse.success("获取团队指导老师成功", teacherDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    
    /**
     * 根据学生ID获取团队
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<TeamDTO>> getTeamsByStudentId(@PathVariable Integer studentId) {
        try {
            List<Team> teams = teamService.getTeamsByStudentId(studentId);
            List<TeamDTO> teamDTOs = teams.stream()
                .map(EntityToDTOConverter::convertToTeamDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生团队成功", teamDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID获取团队
     */
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<TeamDTO>> getTeamsByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Team> teams = teamService.getTeamsByTeacherId(teacherId);
            List<TeamDTO> teamDTOs = teams.stream()
                .map(EntityToDTOConverter::convertToTeamDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师指导团队成功", teamDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成邀请码
     */
    @PostMapping("/{teamId}/invite-code")
    public ApiResponse<InviteCodeResponse> generateInviteCode(@PathVariable Integer teamId) {
        try {
            InviteCodeResponse response = teamService.generateInviteCode(teamId);
            return ApiResponse.success("生成邀请码成功", response);
        } catch (Exception e) {
            logger.error("生成邀请码失败", e);
            return ApiResponse.error("生成邀请码失败: " + e.getMessage());
        }
    }

    /**
     * 通过邀请码加入团队
     */
    @PostMapping("/join-by-invite")
    public ApiResponse<String> joinTeamByInviteCode(@Valid @RequestBody InviteCodeRequest request) {
        try {
            // 从JWT token中获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            teamService.joinTeamByInviteCode(currentUserId, request.getInviteCode());
            return ApiResponse.success("成功加入团队，身份为：无");
        } catch (Exception e) {
            logger.error("通过邀请码加入团队失败", e);
            return ApiResponse.error("加入团队失败: " + e.getMessage());
        }
    }

    /**
     * 踢出团队成员
     */
    @DeleteMapping("/{teamId}/members/{studentId}")
    public ApiResponse<String> removeTeamMember(@PathVariable Integer teamId, @PathVariable Integer studentId) {
        try {
            // 从JWT token中获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有CEO或团队创建者可以踢出成员
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO或团队创建者可以踢出成员");
            }
            
            teamService.removeStudentFromTeam(teamId, studentId);
            return ApiResponse.success("成功踢出成员");
        } catch (Exception e) {
            logger.error("踢出团队成员失败", e);
            return ApiResponse.error("踢出成员失败: " + e.getMessage());
        }
    }

    /**
     * 解散团队
     */
    @DeleteMapping("/{teamId}/dissolve")
    public ApiResponse<String> dissolveTeam(@PathVariable Integer teamId) {
        try {
            // 从JWT token中获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有CEO可以解散团队
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以解散团队");
            }
            
            teamService.dissolveTeam(teamId);
            return ApiResponse.success("团队已解散");
        } catch (Exception e) {
            logger.error("解散团队失败", e);
            return ApiResponse.error("解散团队失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户在团队中的角色
     */
    @GetMapping("/{teamId}/user-role")
    public ApiResponse<String> getUserRoleInTeam(@PathVariable Integer teamId) {
        try {
            // 从JWT token中获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            String role = teamService.getUserRoleInTeam(teamId, currentUserId);
            if (role == null) {
                return ApiResponse.error("用户不在该团队中");
            }
            
            return ApiResponse.success(role);
        } catch (Exception e) {
            logger.error("获取用户团队角色失败", e);
            return ApiResponse.error("获取角色失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户ID
     */
    private Integer getCurrentUserId() {
        try {
            // 从SecurityContext中获取当前认证用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            logger.info("当前认证状态: {}", authentication);
            
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String username = userDetails.getUsername();
                logger.info("当前用户名: {}", username);
                
                // 从用户名中解析用户ID（假设用户名格式为 "userType_userId"）
                if (username.contains("_")) {
                    String[] parts = username.split("_");
                    if (parts.length >= 2) {
                        Integer userId = Integer.parseInt(parts[1]);
                        logger.info("解析到的用户ID: {}", userId);
                        return userId;
                    }
                } else {
                    // 如果用户名不包含下划线，可能是直接的用户ID
                    try {
                        Integer userId = Integer.parseInt(username);
                        logger.info("直接解析用户ID: {}", userId);
                        return userId;
                    } catch (NumberFormatException e) {
                        logger.warn("无法解析用户ID，用户名格式: {}", username);
                    }
                }
            } else {
                logger.warn("未找到有效的认证信息");
            }
        } catch (Exception e) {
            logger.error("获取当前用户ID失败", e);
        }
        return null;
    }

    /**
     * 获取当前用户类型
     */
    private String getCurrentUserType() {
        try {
            // 从SecurityContext中获取当前认证用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
                UserDetails userDetails = (UserDetails) authentication.getPrincipal();
                String username = userDetails.getUsername();
                logger.info("获取用户类型，用户名: {}", username);
                
                // 从用户名中解析用户类型（假设用户名格式为 "userType_userId"）
                if (username.contains("_")) {
                    String[] parts = username.split("_");
                    if (parts.length >= 1) {
                        String userType = parts[0].toUpperCase();
                        logger.info("解析到的用户类型: {}", userType);
                        return userType;
                    }
                } else {
                    // 如果用户名不包含下划线，默认为学生
                    logger.info("用户名不包含下划线，默认为学生");
                    return "STUDENT";
                }
            }
        } catch (Exception e) {
            logger.error("获取当前用户类型失败", e);
        }
        return "STUDENT"; // 默认返回学生
    }
    
    /**
     * 搜索所有可搜索的团队
     */
    @GetMapping("/search")
    public ApiResponse<List<TeamDTO>> searchAllTeams() {
        try {
            List<TeamDTO> teams = teamService.searchAllTeams();
            return ApiResponse.success("搜索成功", teams);
        } catch (Exception e) {
            logger.error("搜索团队失败", e);
            return ApiResponse.error("搜索团队失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据团队名称搜索团队
     */
    @GetMapping("/search/name")
    public ApiResponse<List<TeamDTO>> searchTeamsByName(@RequestParam String teamName) {
        try {
            List<TeamDTO> teams = teamService.searchTeamsByName(teamName);
            return ApiResponse.success("搜索成功", teams);
        } catch (Exception e) {
            logger.error("搜索团队失败", e);
            return ApiResponse.error("搜索团队失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置团队是否可搜索
     */
    @PutMapping("/{teamId}/searchable")
    public ApiResponse<TeamDTO> setTeamSearchable(@PathVariable Integer teamId, @RequestParam Boolean isSearchable) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有CEO可以设置团队可搜索性
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以设置团队可搜索性");
            }
            
            TeamDTO team = teamService.setTeamSearchable(teamId, isSearchable);
            return ApiResponse.success("设置成功", team);
        } catch (Exception e) {
            logger.error("设置团队可搜索性失败", e);
            return ApiResponse.error("设置失败: " + e.getMessage());
        }
    }
    
    /**
     * 转让CEO角色
     */
    @PostMapping("/{teamId}/transfer-ceo")
    public ApiResponse<String> transferCEORole(@PathVariable Integer teamId, @RequestParam Integer targetStudentId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            teamService.transferCEORole(teamId, currentUserId, targetStudentId);
            return ApiResponse.success("CEO角色转让成功", "CEO角色转让成功");
        } catch (Exception e) {
            logger.error("CEO角色转让失败", e);
            return ApiResponse.error("转让失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改团队成员角色
     */
    @PutMapping("/{teamId}/members/{studentId}/role")
    public ApiResponse<String> updateMemberRole(
            @PathVariable Integer teamId, 
            @PathVariable Integer studentId, 
            @RequestParam String newRole) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            teamService.updateMemberRole(teamId, currentUserId, studentId, newRole);
            return ApiResponse.success("成员角色修改成功", "成员角色修改成功");
        } catch (Exception e) {
            logger.error("修改成员角色失败", e);
            return ApiResponse.error("修改失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取团队成员角色列表
     */
    @GetMapping("/{teamId}/member-roles")
    public ApiResponse<List<TeamMember>> getTeamMemberRoles(@PathVariable Integer teamId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限
            if (!teamService.canViewTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，无法查看团队成员信息");
            }
            
            List<TeamMember> memberRoles = teamService.getTeamMemberRoles(teamId);
            return ApiResponse.success("获取成功", memberRoles);
        } catch (Exception e) {
            logger.error("获取团队成员角色失败", e);
            return ApiResponse.error("获取失败: " + e.getMessage());
        }
    }
}
