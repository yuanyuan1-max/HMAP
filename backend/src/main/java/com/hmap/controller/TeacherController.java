package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.TeacherDTO;
import com.hmap.entity.Teacher;
import com.hmap.entity.Team;
import com.hmap.service.TeacherService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 教师控制器
 */
@RestController
@RequestMapping("/teachers")
@CrossOrigin(origins = "*")
public class TeacherController {
    
    @Autowired
    private TeacherService teacherService;
    
    /**
     * 创建教师
     */
    @PostMapping
    public ApiResponse<TeacherDTO> createTeacher(@Valid @RequestBody Teacher teacher) {
        try {
            Teacher createdTeacher = teacherService.createTeacher(teacher);
            TeacherDTO teacherDTO = EntityToDTOConverter.convertToTeacherDTO(createdTeacher);
            return ApiResponse.success("教师创建成功", teacherDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取教师
     */
    @GetMapping("/{id}")
    public ApiResponse<TeacherDTO> getTeacherById(@PathVariable Integer id) {
        try {
            Optional<Teacher> teacher = teacherService.getTeacherById(id);
            if (teacher.isPresent()) {
                TeacherDTO teacherDTO = EntityToDTOConverter.convertToTeacherDTO(teacher.get());
                return ApiResponse.success("获取教师信息成功", teacherDTO);
            } else {
                return ApiResponse.error("教师不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取所有教师
     */
    @GetMapping
    public ApiResponse<List<TeacherDTO>> getAllTeachers() {
        try {
            List<Teacher> teachers = teacherService.getAllTeachers();
            List<TeacherDTO> teacherDTOs = teachers.stream()
                .map(EntityToDTOConverter::convertToTeacherDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师列表成功", teacherDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新教师信息
     */
    @PutMapping("/{id}")
    public ApiResponse<TeacherDTO> updateTeacher(@PathVariable Integer id, @Valid @RequestBody Teacher teacher) {
        try {
            teacher.setId(id);
            Teacher updatedTeacher = teacherService.updateTeacher(teacher);
            TeacherDTO teacherDTO = EntityToDTOConverter.convertToTeacherDTO(updatedTeacher);
            return ApiResponse.success("教师信息更新成功", teacherDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除教师
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTeacher(@PathVariable Integer id) {
        try {
            teacherService.deleteTeacher(id);
            return ApiResponse.success("教师删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 教师指导团队
     */
    @PostMapping("/{teacherId}/teams/{teamId}")
    public ApiResponse<Void> guideTeam(@PathVariable Integer teacherId, @PathVariable Integer teamId) {
        try {
            teacherService.guideTeam(teacherId, teamId);
            return ApiResponse.success("指导团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 教师停止指导团队
     */
    @DeleteMapping("/{teacherId}/teams/{teamId}")
    public ApiResponse<Void> stopGuidingTeam(@PathVariable Integer teacherId, @PathVariable Integer teamId) {
        try {
            teacherService.stopGuidingTeam(teacherId, teamId);
            return ApiResponse.success("停止指导团队成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取教师指导的所有团队
     */
    @GetMapping("/{teacherId}/teams")
    public ApiResponse<List<Team>> getTeacherTeams(@PathVariable Integer teacherId) {
        try {
            List<Team> teams = teacherService.getTeacherTeams(teacherId);
            return ApiResponse.success("获取教师指导团队成功", teams);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师姓名搜索教师
     */
    @GetMapping("/search")
    public ApiResponse<List<Teacher>> searchTeachersByName(@RequestParam String name) {
        try {
            List<Teacher> teachers = teacherService.searchTeachersByName(name);
            return ApiResponse.success("搜索教师成功", teachers);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
