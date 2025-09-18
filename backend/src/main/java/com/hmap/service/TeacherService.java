package com.hmap.service;

import com.hmap.entity.Teacher;
import com.hmap.entity.Team;
import com.hmap.entity.TeacherTeam;
import com.hmap.repository.TeacherRepository;
import com.hmap.repository.TeamRepository;
import com.hmap.repository.TeacherTeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 教师服务类
 */
@Service
@Transactional
public class TeacherService {
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private TeacherTeamRepository teacherTeamRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 创建教师
     */
    public Teacher createTeacher(Teacher teacher) {
        // 检查用户名是否已存在
        if (teacherRepository.existsByUsername(teacher.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查工号是否已存在
        if (teacherRepository.existsByTeacherNo(teacher.getTeacherNo())) {
            throw new RuntimeException("工号已存在");
        }
        
        // 加密密码
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        
        return teacherRepository.save(teacher);
    }
    
    /**
     * 根据ID获取教师
     */
    public Optional<Teacher> getTeacherById(Integer id) {
        return teacherRepository.findById(id);
    }
    
    /**
     * 根据用户名获取教师
     */
    public Optional<Teacher> getTeacherByUsername(String username) {
        return teacherRepository.findByUsername(username);
    }
    
    /**
     * 获取所有教师
     */
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }
    
    /**
     * 更新教师信息
     */
    public Teacher updateTeacher(Teacher teacher) {
        if (!teacherRepository.existsById(teacher.getId())) {
            throw new RuntimeException("教师不存在");
        }
        
        // 如果密码不为空，则加密密码
        if (teacher.getPassword() != null && !teacher.getPassword().isEmpty()) {
            teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        } else {
            // 保持原密码
            Teacher existingTeacher = teacherRepository.findById(teacher.getId()).get();
            teacher.setPassword(existingTeacher.getPassword());
        }
        
        return teacherRepository.save(teacher);
    }
    
    /**
     * 删除教师
     */
    public void deleteTeacher(Integer id) {
        if (!teacherRepository.existsById(id)) {
            throw new RuntimeException("教师不存在");
        }
        teacherRepository.deleteById(id);
    }
    
    /**
     * 教师指导团队
     */
    public void guideTeam(Integer teacherId, Integer teamId) {
        // 检查教师是否存在
        if (!teacherRepository.existsById(teacherId)) {
            throw new RuntimeException("教师不存在");
        }
        
        // 检查团队是否存在
        if (!teamRepository.existsById(teamId)) {
            throw new RuntimeException("团队不存在");
        }
        
        // 检查是否已经在指导该团队
        if (teacherTeamRepository.existsByIdTeacherIdAndIdTeamId(teacherId, teamId)) {
            throw new RuntimeException("教师已在指导该团队");
        }
        
        // 创建教师-团队关系
        TeacherTeam teacherTeam = new TeacherTeam();
        TeacherTeam.TeacherTeamId id = new TeacherTeam.TeacherTeamId();
        id.setTeacherId(teacherId);
        id.setTeamId(teamId);
        teacherTeam.setId(id);
        
        teacherTeamRepository.save(teacherTeam);
    }
    
    /**
     * 教师停止指导团队
     */
    public void stopGuidingTeam(Integer teacherId, Integer teamId) {
        if (!teacherTeamRepository.existsByIdTeacherIdAndIdTeamId(teacherId, teamId)) {
            throw new RuntimeException("教师不在指导该团队");
        }
        
        teacherTeamRepository.deleteByIdTeacherIdAndIdTeamId(teacherId, teamId);
    }
    
    /**
     * 获取教师指导的所有团队
     */
    public List<Team> getTeacherTeams(Integer teacherId) {
        return teamRepository.findByTeacherId(teacherId);
    }
    
    /**
     * 根据教师姓名搜索教师
     */
    public List<Teacher> searchTeachersByName(String name) {
        return teacherRepository.findByNameContaining(name);
    }
}
