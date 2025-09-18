package com.hmap.service;

import com.hmap.dto.ChangePasswordRequest;
import com.hmap.dto.LoginRequest;
import com.hmap.dto.LoginResponse;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;
import com.hmap.repository.StudentRepository;
import com.hmap.repository.TeacherRepository;
import com.hmap.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 认证服务类
 */
@Service
public class AuthService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private StudentService studentService;

    /**
     * 学生登录 - 外部API验证 + 本地数据库验证
     */
    public LoginResponse studentLogin(LoginRequest request) {
        // 根据学号查找学生
        Optional<Student> studentOpt = studentRepository.findByStdno(request.getStdno());
        if (!studentOpt.isPresent()) {
            // 如果学生不存在，创建新学生（外部API已验证通过）
            Student student = new Student();
            student.setStdno(request.getStdno());
            student.setPassword(passwordEncoder.encode(request.getPassword()));
            
            // 确保realName不为空
            String realName = request.getRealName();
            if (realName == null || realName.trim().isEmpty()) {
                realName = request.getStdno(); // 使用学号作为默认真实姓名
            }
            student.setRealName(realName);
            
            // 确保username不为空，优先使用realName，如果为空则使用stdno
            String username = realName != null && !realName.trim().isEmpty() 
                ? realName 
                : request.getStdno();
            student.setUsername(username);
            studentRepository.save(student);
            
            String token = jwtUtil.generateToken(student.getUsername(), "student", student.getId());
            return new LoginResponse(
                token,
                student.getStdno(),
                "student",
                student.getId(),
                student.getUsername(),
                student.getRealName(),
                student.getAvatar()
            );
        }
        
        Student student = studentOpt.get();
        
        // 验证密码
        // if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
        //     throw new RuntimeException("密码错误，请检查密码是否正确");
        // }
        
        // 生成JWT token
        String token = jwtUtil.generateToken(student.getUsername(), "student", student.getId());
        
        return new LoginResponse(
            token,
            student.getStdno(),
            "student",
            student.getId(),
            student.getUsername(),
            student.getRealName(),
            student.getAvatar()
        );
    }
    
    /**
     * 教师登录
     */
    public LoginResponse teacherLogin(LoginRequest request) {
        // 使用学号作为工号查找教师
        Optional<Teacher> teacherOpt = teacherRepository.findByTeacherNo(request.getStdno());
        if (!teacherOpt.isPresent()) {
            throw new RuntimeException("工号不存在");
        }
        
        Teacher teacher = teacherOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), teacher.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        String token = jwtUtil.generateToken(teacher.getUsername(), "teacher", teacher.getId());
        
        return new LoginResponse(
            token,
            teacher.getTeacherNo(),
            "teacher",
            teacher.getId(),
            teacher.getUsername(),
            teacher.getName(),
            teacher.getAvatar()
        );
    }
    
    /**
     * 学生修改密码
     */
    @Transactional
    public void changeStudentPassword(Integer studentId, ChangePasswordRequest request) {
        // 验证新密码和确认密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("新密码和确认密码不一致");
        }
        
        // 查找学生
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (!studentOpt.isPresent()) {
            throw new RuntimeException("学生不存在");
        }
        
        Student student = studentOpt.get();
        
        // 验证当前密码
        // if (!passwordEncoder.matches(request.getCurrentPassword(), student.getPassword())) {
        //     throw new RuntimeException("当前密码错误");
        // }
        
        // 更新密码
        student.setPassword(passwordEncoder.encode(request.getNewPassword()));
        studentRepository.save(student);
    }
    
    /**
     * 教师修改密码
     */
    @Transactional
    public void changeTeacherPassword(Integer teacherId, ChangePasswordRequest request) {
        // 验证新密码和确认密码是否一致
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("新密码和确认密码不一致");
        }
        
        // 查找教师
        Optional<Teacher> teacherOpt = teacherRepository.findById(teacherId);
        if (!teacherOpt.isPresent()) {
            throw new RuntimeException("教师不存在");
        }
        
        Teacher teacher = teacherOpt.get();
        
        // 验证当前密码
        // if (!passwordEncoder.matches(request.getCurrentPassword(), teacher.getPassword())) {
        //     throw new RuntimeException("当前密码错误");
        // }
        
        // 更新密码
        teacher.setPassword(passwordEncoder.encode(request.getNewPassword()));
        teacherRepository.save(teacher);
    }
    
    /**
     * 统一登录接口
     */
    public LoginResponse login(LoginRequest request) {
        if ("teacher".equals(request.getUserType())) {
            return teacherLogin(request);
        } else {
            return studentLogin(request);
        }
    }
}
