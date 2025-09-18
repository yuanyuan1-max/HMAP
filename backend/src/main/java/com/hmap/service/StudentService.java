package com.hmap.service;

import com.hmap.entity.Student;
import com.hmap.entity.Team;
import com.hmap.entity.TeamMember;
import com.hmap.repository.StudentRepository;
import com.hmap.repository.TeamRepository;
import com.hmap.repository.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 学生服务类
 */
@Service
@Transactional
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 创建学生
     */
    public Student createStudent(Student student) {
        // 检查用户名是否已存在
        if (studentRepository.existsByUsername(student.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查学号是否已存在
        if (studentRepository.existsByStdno(student.getStdno())) {
            throw new RuntimeException("学号已存在");
        }
        
        // 加密密码
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        
        return studentRepository.save(student);
    }
    
    /**
     * 根据ID获取学生
     */
    public Optional<Student> getStudentById(Integer id) {
        return studentRepository.findById(id);
    }
    
    /**
     * 根据用户名获取学生
     */
    public Optional<Student> getStudentByUsername(String username) {
        return studentRepository.findByUsername(username);
    }
    
    /**
     * 获取所有学生
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    
    /**
     * 更新学生信息
     */
    public Student updateStudent(Student student) {
        if (!studentRepository.existsById(student.getId())) {
            throw new RuntimeException("学生不存在");
        }
        
        // 如果密码不为空，则加密密码
        if (student.getPassword() != null && !student.getPassword().isEmpty()) {
            student.setPassword(passwordEncoder.encode(student.getPassword()));
        } else {
            // 保持原密码
            Student existingStudent = studentRepository.findById(student.getId()).get();
            student.setPassword(existingStudent.getPassword());
        }
        
        return studentRepository.save(student);
    }
    
    /**
     * 删除学生
     */
    public void deleteStudent(Integer id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("学生不存在");
        }
        studentRepository.deleteById(id);
    }
    
    /**
     * 学生加入团队
     */
    public void joinTeam(Integer studentId, Integer teamId, String role) {
        // 检查学生是否存在
        if (!studentRepository.existsById(studentId)) {
            throw new RuntimeException("学生不存在");
        }
        
        // 检查团队是否存在
        if (!teamRepository.existsById(teamId)) {
            throw new RuntimeException("团队不存在");
        }
        
        // 检查是否已经在团队中
        if (teamMemberRepository.existsByIdStudentIdAndIdTeamId(studentId, teamId)) {
            throw new RuntimeException("学生已在该团队中");
        }
        
        // 创建团队成员关系
        TeamMember teamMember = new TeamMember();
        TeamMember.TeamMemberId id = new TeamMember.TeamMemberId();
        id.setStudentId(studentId);
        id.setTeamId(teamId);
        teamMember.setId(id);
        teamMember.setRole(role);
        
        teamMemberRepository.save(teamMember);
    }
    
    /**
     * 学生退出团队
     */
    public void leaveTeam(Integer studentId, Integer teamId) {
        if (!teamMemberRepository.existsByIdStudentIdAndIdTeamId(studentId, teamId)) {
            throw new RuntimeException("学生不在该团队中");
        }
        
        teamMemberRepository.deleteByIdStudentIdAndIdTeamId(studentId, teamId);
    }
    
    /**
     * 获取学生所属的所有团队
     */
    public List<Team> getStudentTeams(Integer studentId) {
        return teamRepository.findByStudentId(studentId);
    }
    
    /**
     * 根据真实姓名搜索学生
     */
    public List<Student> searchStudentsByName(String realName) {
        return studentRepository.findByRealNameContaining(realName);
    }
}
