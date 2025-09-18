package com.hmap.util;

import com.hmap.dto.TeamDTO;
import com.hmap.dto.TeamJoinRequestDTO;
import com.hmap.entity.Team;
import com.hmap.entity.TeamJoinRequest;
import com.hmap.entity.Student;
import com.hmap.entity.Teacher;

/**
 * 团队相关DTO转换器
 */
public class TeamDTOConverter {
    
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
        dto.setProjectCount(team.getProjectCount());
        dto.setStudentCount(team.getStudentCount());
        dto.setTeacherCount(team.getTeacherCount());
        dto.setIsSearchable(team.getIsSearchable());
        
        return dto;
    }
    
    /**
     * 将TeamJoinRequest实体转换为TeamJoinRequestDTO
     */
    public static TeamJoinRequestDTO convertToTeamJoinRequestDTO(TeamJoinRequest request) {
        if (request == null) {
            return null;
        }
        
        TeamJoinRequestDTO dto = new TeamJoinRequestDTO();
        dto.setId(request.getId());
        dto.setTeamId(request.getTeamId());
        dto.setStudentId(request.getStudentId());
        dto.setStatus(request.getStatus());
        dto.setRequestMessage(request.getRequestMessage());
        dto.setResponseMessage(request.getResponseMessage());
        dto.setRequestedAt(request.getRequestedAt());
        dto.setRespondedAt(request.getRespondedAt());
        dto.setResponderId(request.getResponderId());
        
        return dto;
    }
    
    /**
     * 将TeamJoinRequest实体转换为TeamJoinRequestDTO（包含团队名称）
     */
    public static TeamJoinRequestDTO convertToTeamJoinRequestDTO(TeamJoinRequest request, String teamName) {
        TeamJoinRequestDTO dto = convertToTeamJoinRequestDTO(request);
        if (dto != null) {
            dto.setTeamName(teamName);
        }
        return dto;
    }
    
    /**
     * 将TeamJoinRequest实体转换为TeamJoinRequestDTO（包含学生信息）
     */
    public static TeamJoinRequestDTO convertToTeamJoinRequestDTO(TeamJoinRequest request, Student student) {
        TeamJoinRequestDTO dto = convertToTeamJoinRequestDTO(request);
        if (dto != null && student != null) {
            dto.setStudentName(student.getRealName());
            dto.setStudentStdno(student.getStdno());
        }
        return dto;
    }
    
    /**
     * 将TeamJoinRequest实体转换为TeamJoinRequestDTO（包含完整信息）
     */
    public static TeamJoinRequestDTO convertToTeamJoinRequestDTO(TeamJoinRequest request, String teamName, Student student, String responderName) {
        TeamJoinRequestDTO dto = convertToTeamJoinRequestDTO(request);
        if (dto != null) {
            dto.setTeamName(teamName);
            if (student != null) {
                dto.setStudentName(student.getRealName());
                dto.setStudentStdno(student.getStdno());
            }
            dto.setResponderName(responderName);
        }
        return dto;
    }
}
