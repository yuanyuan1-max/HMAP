package com.hmap.service;

import com.hmap.entity.Project;
import com.hmap.entity.Team;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;
import com.hmap.entity.TeamMember;
import com.hmap.repository.ProjectRepository;
import com.hmap.repository.TeamRepository;
import com.hmap.repository.StudentRepository;
import com.hmap.repository.TeacherRepository;
import com.hmap.repository.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 项目服务类
 */
@Service
@Transactional
public class ProjectService {
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    
    @Value("${hmap.environment.strict-team-size-validation:true}")
    private boolean strictTeamSizeValidation;
    
    /**
     * 创建项目
     */
    public Project createProject(Project project) {
        // 检查团队是否存在
        Optional<Team> teamOpt = teamRepository.findById(project.getTeamId());
        if (!teamOpt.isPresent()) {
            throw new RuntimeException("团队不存在");
        }
        
        Team team = teamOpt.get();
        
        // 验证团队人数要求（5-15人）- 根据环境配置决定是否严格验证
        if (strictTeamSizeValidation && (team.getStudentCount() < 5 || team.getStudentCount() > 15)) {
            throw new RuntimeException("团队人数为" + team.getStudentCount() + "人，不符合要求（5-15人）");
        }
        
        // 检查项目名称在团队中是否已存在
        if (projectRepository.existsByProjectNameAndTeamId(project.getProjectName(), project.getTeamId())) {
            throw new RuntimeException("该团队中已存在同名项目");
        }
        
        // 设置模块数量初始值
        project.setModuleCount(0);
        
        // 保存项目
        Project savedProject = projectRepository.save(project);
        
        // 更新团队项目数量
        updateTeamProjectCount(project.getTeamId());
        
        return savedProject;
    }
    
    /**
     * 更新团队项目数量
     */
    private void updateTeamProjectCount(Integer teamId) {
        Team team = teamRepository.findById(teamId).orElse(null);
        if (team != null) {
            Long count = projectRepository.countByTeamId(teamId);
            team.setProjectCount(count != null ? count.intValue() : 0);
            teamRepository.save(team);
        }
    }
    
    /**
     * 根据ID获取项目
     */
    public Optional<Project> getProjectById(Integer id) {
        return projectRepository.findById(id);
    }
    
    /**
     * 获取所有项目
     */
    public List<Project> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        
        // 设置模块数量
        for (Project project : projects) {
            project.setModuleCount(project.getModules() != null ? project.getModules().size() : 0);
        }
        
        return projects;
    }
    
    /**
     * 更新项目信息
     */
    public Project updateProject(Project project) {
        if (!projectRepository.existsById(project.getId())) {
            throw new RuntimeException("项目不存在");
        }
        
        return projectRepository.save(project);
    }
    
    /**
     * 删除项目
     */
    public void deleteProject(Integer id) {
        if (!projectRepository.existsById(id)) {
            throw new RuntimeException("项目不存在");
        }
        
        // 获取项目信息以便更新团队统计
        Project project = projectRepository.findById(id).orElse(null);
        Integer teamId = project != null ? project.getTeamId() : null;
        
        projectRepository.deleteById(id);
        
        // 更新团队项目数量
        if (teamId != null) {
            updateTeamProjectCount(teamId);
        }
    }
    
    /**
     * 根据团队ID获取项目列表
     */
    public List<Project> getProjectsByTeamId(Integer teamId) {
        return projectRepository.findByTeamId(teamId);
    }
    
    /**
     * 根据比赛类型获取项目列表
     */
    public List<Project> getProjectsByCompetitionType(String competitionType) {
        return projectRepository.findByCompetitionType(competitionType);
    }
    
    /**
     * 根据学生ID获取项目列表（通过团队关系）
     */
    public List<Project> getProjectsByStudentId(Integer studentId) {
        return projectRepository.findByStudentId(studentId);
    }
    
    /**
     * 根据教师ID获取项目列表（通过团队关系）
     */
    public List<Project> getProjectsByTeacherId(Integer teacherId) {
        return projectRepository.findByTeacherId(teacherId);
    }
    
    /**
     * 根据项目名称搜索项目
     */
    public List<Project> searchProjectsByName(String projectName) {
        return projectRepository.findByProjectNameContaining(projectName);
    }
    
    /**
     * 检查学生是否有权限访问项目
     */
    public boolean hasStudentAccessToProject(Integer studentId, Integer projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            return false;
        }
        
        Project project = projectOpt.get();
        List<Project> studentProjects = projectRepository.findByStudentId(studentId);
        
        return studentProjects.stream()
                .anyMatch(p -> p.getId().equals(projectId));
    }
    
    /**
     * 检查教师是否有权限访问项目
     */
    public boolean hasTeacherAccessToProject(Integer teacherId, Integer projectId) {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            return false;
        }
        
        Project project = projectOpt.get();
        List<Project> teacherProjects = projectRepository.findByTeacherId(teacherId);
        
        return teacherProjects.stream()
                .anyMatch(p -> p.getId().equals(projectId));
    }
    
    /**
     * 检查用户是否可以管理项目（项目创建者或团队成员）
     */
    public boolean canManageProject(Integer projectId, Integer userId) {
        try {
            Optional<Project> projectOpt = projectRepository.findById(projectId);
            if (!projectOpt.isPresent()) {
                return false;
            }
            
            Project project = projectOpt.get();
            Integer teamId = project.getTeamId();
            
            // 检查是否是项目创建者
            if (project.getCreatorStudentId() != null && project.getCreatorStudentId().equals(userId)) {
                return true;
            }
            
            // 检查是否是团队成员
            TeamMember.TeamMemberId teamMemberId = new TeamMember.TeamMemberId(userId, teamId);
            return teamMemberRepository.findById(teamMemberId).isPresent();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查用户是否可以查看项目（项目创建者、团队成员或指导老师）
     */
    public boolean canViewProject(Integer projectId, Integer userId) {
        try {
            Optional<Project> projectOpt = projectRepository.findById(projectId);
            if (!projectOpt.isPresent()) {
                return false;
            }
            
            Project project = projectOpt.get();
            Integer teamId = project.getTeamId();
            
            // 检查是否是项目创建者
            if (project.getCreatorStudentId() != null && project.getCreatorStudentId().equals(userId)) {
                return true;
            }
            
            // 检查是否是团队成员
            TeamMember.TeamMemberId teamMemberId = new TeamMember.TeamMemberId(userId, teamId);
            if (teamMemberRepository.findById(teamMemberId).isPresent()) {
                return true;
            }
            
            // 检查是否是指导老师
            return hasTeacherAccessToProject(userId, projectId);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 根据用户ID获取项目列表（自动判断用户类型）
     */
    public List<Project> getProjectsByUserId(Integer userId) {
        try {
            // 先尝试作为学生查询
            List<Project> studentProjects = getProjectsByStudentId(userId);
            if (!studentProjects.isEmpty()) {
                return studentProjects;
            }
            
            // 再尝试作为教师查询
            List<Project> teacherProjects = getProjectsByTeacherId(userId);
            return teacherProjects;
        } catch (Exception e) {
            // 如果查询失败，返回空列表
            return List.of();
        }
    }
}
