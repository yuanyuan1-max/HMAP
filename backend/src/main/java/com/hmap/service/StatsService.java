package com.hmap.service;

import com.hmap.entity.Comment;
import com.hmap.entity.Module;
import com.hmap.entity.Project;
import com.hmap.entity.ProjectFile;
import com.hmap.entity.Student;
import com.hmap.entity.Team;
import com.hmap.entity.Teacher;
import com.hmap.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务
 */
@Service
public class StatsService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    @Autowired
    private ProjectFileRepository projectFileRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    
    @Autowired
    private TeacherTeamRepository teacherTeamRepository;
    
    /**
     * 获取用户统计数据
     */
    public Map<String, Object> getUserStats(Integer userId, String userType) {
        Map<String, Object> stats = new HashMap<>();
        
        if ("student".equals(userType)) {
            // 学生统计
            List<Team> teams = teamRepository.findByStudentId(userId);
            List<Project> projects = projectRepository.findByStudentId(userId);
            List<Module> modules = moduleRepository.findByStudentId(userId);
            // List<ProjectFile> files = projectFileRepository.findByStudentId(userId); // 暂时注释，表不存在
            
            stats.put("teams", teams.size());
            stats.put("projects", projects.size());
            stats.put("modules", modules.size());
            stats.put("files", 0); // 暂时设为0
            
        } else if ("teacher".equals(userType)) {
            // 教师统计
            List<Team> teams = teamRepository.findByTeacherId(userId);
            List<Project> projects = projectRepository.findByTeacherId(userId);
            List<Module> modules = moduleRepository.findByTeacherId(userId);
            List<Comment> comments = commentRepository.findByTeacherId(userId);
            
            stats.put("teams", teams.size());
            stats.put("projects", projects.size());
            stats.put("modules", modules.size());
            stats.put("comments", comments.size());
        }
        
        return stats;
    }
    
    /**
     * 获取系统总体统计
     */
    public Map<String, Object> getOverviewStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long studentCount = studentRepository.count();
        long teacherCount = teacherRepository.count();
        long teamCount = teamRepository.count();
        long projectCount = projectRepository.count();
        long moduleCount = moduleRepository.count();
        long fileCount = projectFileRepository.count();
        long commentCount = commentRepository.count();
        
        stats.put("students", studentCount);
        stats.put("teachers", teacherCount);
        stats.put("teams", teamCount);
        stats.put("projects", projectCount);
        stats.put("modules", moduleCount);
        stats.put("files", fileCount);
        stats.put("comments", commentCount);
        
        return stats;
    }
}
