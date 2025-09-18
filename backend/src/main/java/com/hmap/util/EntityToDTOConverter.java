package com.hmap.util;

import com.hmap.dto.*;
import com.hmap.entity.Comment;
import com.hmap.entity.Feedback;
import com.hmap.entity.Project;
import com.hmap.entity.ProjectFile;
import com.hmap.entity.Student;
import com.hmap.entity.Team;
import com.hmap.entity.Teacher;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 实体类到DTO的转换工具
 * 用于避免循环引用问题
 */
public class EntityToDTOConverter {
    
    /**
     * 将Team实体转换为TeamDTO
     */
    public static TeamDTO convertToTeamDTO(Team team) {
        if (team == null) {
            return null;
        }
        
        TeamDTO dto = new TeamDTO();
        dto.setId(team.getId());
        dto.setTeamName(team.getTeamName());
        dto.setCreatedAt(team.getCreatedAt());
        
        // 使用统计字段（避免循环引用）
        dto.setProjectCount(team.getProjectCount() != null ? team.getProjectCount() : 0);
        dto.setStudentCount(team.getStudentCount() != null ? team.getStudentCount() : 0);
        dto.setTeacherCount(team.getTeacherCount() != null ? team.getTeacherCount() : 0);
        dto.setIsSearchable(team.getIsSearchable() != null ? team.getIsSearchable() : true);
        
        return dto;
    }
    
    /**
     * 将Team实体转换为TeamDTO（包含详细信息）
     */
    public static TeamDTO convertToTeamDTOWithDetails(Team team) {
        TeamDTO dto = convertToTeamDTO(team);
        if (dto == null) {
            return null;
        }
        
        // 转换学生信息
        if (team.getStudents() != null) {
            List<TeamDTO.TeamStudentDTO> studentDTOs = team.getStudents().stream()
                .map(EntityToDTOConverter::convertToTeamStudentDTO)
                .collect(Collectors.toList());
            dto.setStudents(studentDTOs);
        }
        
        // 转换教师信息
        if (team.getTeachers() != null) {
            List<TeamDTO.TeamTeacherDTO> teacherDTOs = team.getTeachers().stream()
                .map(EntityToDTOConverter::convertToTeamTeacherDTO)
                .collect(Collectors.toList());
            dto.setTeachers(teacherDTOs);
        }
        
        return dto;
    }
    
    /**
     * 将Student实体转换为TeamStudentDTO
     */
    private static TeamDTO.TeamStudentDTO convertToTeamStudentDTO(Student student) {
        if (student == null) {
            return null;
        }
        
        TeamDTO.TeamStudentDTO dto = new TeamDTO.TeamStudentDTO();
        dto.setId(student.getId());
        dto.setStdno(student.getStdno());
        dto.setUsername(student.getUsername());
        dto.setRealName(student.getRealName());
        dto.setAvatar(student.getAvatar());
        
        return dto;
    }
    
    /**
     * 将Teacher实体转换为TeamTeacherDTO
     */
    private static TeamDTO.TeamTeacherDTO convertToTeamTeacherDTO(Teacher teacher) {
        if (teacher == null) {
            return null;
        }
        
        TeamDTO.TeamTeacherDTO dto = new TeamDTO.TeamTeacherDTO();
        dto.setId(teacher.getId());
        dto.setUsername(teacher.getUsername());
        // dto.setTeacherNo(teacher.getTeacherNo());
        dto.setName(teacher.getName());
        dto.setAvatar(teacher.getAvatar());
        
        return dto;
    }
    
    /**
     * 将Project实体转换为ProjectDTO
     */
    public static ProjectDTO convertToProjectDTO(Project project) {
        if (project == null) {
            return null;
        }
        
        ProjectDTO dto = new ProjectDTO();
        dto.setId(project.getId());
        dto.setProjectName(project.getProjectName());
        dto.setCompetitionType(project.getCompetitionType());
        dto.setTeamId(project.getTeamId());
        dto.setCreatedAt(project.getCreatedAt());
        
        // 设置关联对象数量（避免循环引用）
        dto.setModuleCount(project.getModules() != null ? project.getModules().size() : 0);
        dto.setCommentCount(project.getComments() != null ? project.getComments().size() : 0);
        
        return dto;
    }
    
    /**
     * 将Module实体转换为ModuleDTO
     */
    public static ModuleDTO convertToModuleDTO(com.hmap.entity.Module module) {
        if (module == null) {
            return null;
        }
        
        ModuleDTO dto = new ModuleDTO();
        dto.setId(module.getId());
        dto.setModuleName(module.getModuleName());
        dto.setProjectId(module.getProjectId());
        dto.setResponsibleStudentId(module.getResponsibleStudentId());
        dto.setCreatedAt(module.getCreatedAt());
        dto.setModuleContent(module.getModuleContent());
        dto.setRole(module.getRole());
        dto.setIsTemplateGenerated(module.getIsTemplateGenerated());
        dto.setTemplateId(module.getTemplateId());
        dto.setDescription(module.getDescription());
        dto.setUpdatedAt(module.getUpdatedAt());
        
        // 设置关联对象数量（避免循环引用）
        dto.setCommentCount(module.getComments() != null ? module.getComments().size() : 0);
        
        return dto;
    }
    
    /**
     * 将Comment实体转换为CommentDTO
     */
    public static CommentDTO convertToCommentDTO(Comment comment) {
        if (comment == null) {
            return null;
        }
        
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setTeacherId(comment.getTeacherId());
        dto.setProjectId(comment.getProjectId());
        dto.setModuleId(comment.getModuleId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        
        // 设置老师信息
        if (comment.getTeacher() != null) {
            CommentDTO.TeacherInfo teacherInfo = new CommentDTO.TeacherInfo();
            teacherInfo.setId(comment.getTeacher().getId());
            teacherInfo.setRealName(comment.getTeacher().getName());
            teacherInfo.setUsername(comment.getTeacher().getUsername());
            teacherInfo.setAvatar(comment.getTeacher().getAvatar());
            dto.setTeacher(teacherInfo);
        }
        
        return dto;
    }
    
    /**
     * 将Student实体转换为StudentDTO
     */
    public static StudentDTO convertToStudentDTO(Student student) {
        if (student == null) {
            return null;
        }
        
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setStdno(student.getStdno());
        dto.setUsername(student.getUsername());
        dto.setRealName(student.getRealName());
        dto.setAvatar(student.getAvatar());
        dto.setCreatedAt(student.getCreatedAt());
        
        // 设置关联对象数量（避免循环引用）
        dto.setTeamCount(student.getTeams() != null ? student.getTeams().size() : 0);
        dto.setResponsibleModuleCount(student.getResponsibleModules() != null ? student.getResponsibleModules().size() : 0);
        
        return dto;
    }
    
    /**
     * 将Student实体转换为StudentDTO（包含职位信息）
     */
    public static StudentDTO convertToStudentDTOWithRole(Student student, String role) {
        StudentDTO dto = convertToStudentDTO(student);
        if (dto != null) {
            dto.setRole(role);
        }
        return dto;
    }
    
    /**
     * 将Teacher实体转换为TeacherDTO
     */
    public static TeacherDTO convertToTeacherDTO(Teacher teacher) {
        if (teacher == null) {
            return null;
        }
        
        TeacherDTO dto = new TeacherDTO();
        dto.setId(teacher.getId());
        dto.setUsername(teacher.getUsername());
        // dto.setTeacherNo(teacher.getTeacherNo());
        dto.setName(teacher.getName());
        dto.setAvatar(teacher.getAvatar());
        dto.setCreatedAt(teacher.getCreatedAt());
        
        // 设置关联对象数量（避免循环引用）
        dto.setTeamCount(teacher.getTeams() != null ? teacher.getTeams().size() : 0);
        dto.setCommentCount(teacher.getComments() != null ? teacher.getComments().size() : 0);
        
        return dto;
    }
    
    /**
     * 将ProjectFile实体转换为ProjectFileDTO
     */
    public static ProjectFileDTO convertToProjectFileDTO(ProjectFile projectFile) {
        if (projectFile == null) {
            return null;
        }
        
        ProjectFileDTO dto = new ProjectFileDTO();
        dto.setId(projectFile.getId());
        dto.setFileName(projectFile.getFileName());
        dto.setOriginalName(projectFile.getOriginalName());  // 使用前端需要的字段名
        dto.setFilePath(projectFile.getFilePath());
        dto.setFileSize(projectFile.getFileSize());
        dto.setFileType(projectFile.getFileType());
        dto.setModuleId(projectFile.getModuleId());
        dto.setProjectId(projectFile.getProjectId());
        
        // 设置上传者信息
        dto.setUploaderId(projectFile.getUploaderId());
        dto.setUploaderType(projectFile.getUploaderType());
        
        // 根据uploaderType设置studentId或teacherId
        if ("student".equals(projectFile.getUploaderType())) {
            dto.setStudentId(projectFile.getUploaderId());
            dto.setTeacherId(null);
        } else if ("teacher".equals(projectFile.getUploaderType())) {
            dto.setTeacherId(projectFile.getUploaderId());
            dto.setStudentId(null);
        }
        
        dto.setCreatedAt(projectFile.getCreatedAt());  // 使用前端需要的字段名
        
        return dto;
    }
    
    /**
     * 将Feedback实体转换为FeedbackDTO
     */
    public static FeedbackDTO convertToFeedbackDTO(Feedback feedback) {
        if (feedback == null) {
            return null;
        }
        
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(feedback.getId());
        dto.setType(feedback.getType());
        dto.setPriority(feedback.getPriority());
        dto.setTitle(feedback.getTitle());
        dto.setDescription(feedback.getDescription());
        dto.setContact(feedback.getContact());
        dto.setUserId(feedback.getUserId());
        dto.setUserName(feedback.getUserName());
        dto.setCreatedAt(feedback.getCreatedAt());
        dto.setStatus(feedback.getStatus());
        dto.setAdminReply(feedback.getAdminReply());
        dto.setRepliedAt(feedback.getRepliedAt());
        
        return dto;
    }
}
