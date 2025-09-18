package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.StudentDTO;
import com.hmap.entity.Student;
import com.hmap.entity.Team;
import com.hmap.service.StudentService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 学生控制器
 */
@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    /**
     * 创建学生
     */
    @PostMapping
    public ApiResponse<Student> createStudent(@Valid @RequestBody Student student) {
        try {
            Student createdStudent = studentService.createStudent(student);
            return ApiResponse.success("学生创建成功", createdStudent);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取学生
     */
    @GetMapping("/{id}")
    public ApiResponse<Student> getStudentById(@PathVariable Integer id) {
        try {
            Optional<Student> student = studentService.getStudentById(id);
            if (student.isPresent()) {
                return ApiResponse.success("获取学生信息成功", student.get());
            } else {
                return ApiResponse.error("学生不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取所有学生
     */
    @GetMapping
    public ApiResponse<List<StudentDTO>> getAllStudents() {
        try {
            List<Student> students = studentService.getAllStudents();
            List<StudentDTO> studentDTOs = students.stream()
                .map(EntityToDTOConverter::convertToStudentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生列表成功", studentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新学生信息
     */
    @PutMapping("/{id}")
    public ApiResponse<Student> updateStudent(@PathVariable Integer id, @Valid @RequestBody Student student) {
        try {
            student.setId(id);
            Student updatedStudent = studentService.updateStudent(student);
            return ApiResponse.success("学生信息更新成功", updatedStudent);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteStudent(@PathVariable Integer id) {
        try {
            studentService.deleteStudent(id);
            return ApiResponse.success("学生删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 学生加入团队
     */
    @PostMapping("/{studentId}/teams/{teamId}")
    public ApiResponse<Void> joinTeam(@PathVariable Integer studentId, 
                                    @PathVariable Integer teamId,
                                    @RequestParam String role) {
        try {
            studentService.joinTeam(studentId, teamId, role);
            return ApiResponse.success("加入团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 学生退出团队
     */
    @DeleteMapping("/{studentId}/teams/{teamId}")
    public ApiResponse<Void> leaveTeam(@PathVariable Integer studentId, @PathVariable Integer teamId) {
        try {
            studentService.leaveTeam(studentId, teamId);
            return ApiResponse.success("退出团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取学生所属的所有团队
     */
    @GetMapping("/{studentId}/teams")
    public ApiResponse<List<Team>> getStudentTeams(@PathVariable Integer studentId) {
        try {
            List<Team> teams = studentService.getStudentTeams(studentId);
            return ApiResponse.success("获取学生团队列表成功", teams);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据真实姓名搜索学生
     */
    @GetMapping("/search")
    public ApiResponse<List<Student>> searchStudentsByName(@RequestParam String realName) {
        try {
            List<Student> students = studentService.searchStudentsByName(realName);
            return ApiResponse.success("搜索学生成功", students);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
