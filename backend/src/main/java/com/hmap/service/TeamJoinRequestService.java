package com.hmap.service;

import com.hmap.entity.TeamJoinRequest;
import com.hmap.entity.TeamMember;
import com.hmap.entity.Student;
import com.hmap.entity.Team;
import com.hmap.dto.TeamJoinRequestDTO;
import com.hmap.repository.TeamJoinRequestRepository;
import com.hmap.repository.TeamMemberRepository;
import com.hmap.repository.TeamRepository;
import com.hmap.repository.StudentRepository;
import com.hmap.util.TeamDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 团队加入申请服务类
 */
@Service
@Transactional
public class TeamJoinRequestService {
    
    @Autowired
    private TeamJoinRequestRepository teamJoinRequestRepository;
    
    @Autowired
    private TeamMemberRepository teamMemberRepository;
    
    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    /**
     * 创建加入申请
     */
    public TeamJoinRequest createJoinRequest(Integer teamId, Integer studentId, String requestMessage) {
        // 检查是否已经存在待审核的申请
        Optional<TeamJoinRequest> existingRequest = teamJoinRequestRepository
                .findByTeamIdAndStudentIdAndStatus(teamId, studentId, "PENDING");
        
        if (existingRequest.isPresent()) {
            throw new RuntimeException("您已经向该团队提交了加入申请，请等待审核");
        }
        
        // 检查是否已经是团队成员
        TeamMember.TeamMemberId teamMemberId = new TeamMember.TeamMemberId(studentId, teamId);
        if (teamMemberRepository.existsById(teamMemberId)) {
            throw new RuntimeException("您已经是该团队的成员");
        }
        
        // 创建申请
        TeamJoinRequest request = new TeamJoinRequest();
        request.setTeamId(teamId);
        request.setStudentId(studentId);
        request.setRequestMessage(requestMessage);
        request.setStatus("PENDING");
        
        return teamJoinRequestRepository.save(request);
    }
    
    /**
     * 获取团队的所有申请
     */
    public List<TeamJoinRequestDTO> getTeamJoinRequests(Integer teamId) {
        List<TeamJoinRequest> requests = teamJoinRequestRepository.findByTeamIdOrderByRequestedAtDesc(teamId);
        return requests.stream()
                .map(request -> {
                    // 获取团队名称
                    String teamName = teamRepository.findById(request.getTeamId())
                            .map(Team::getTeamName)
                            .orElse("未知团队");
                    
                    // 获取学生信息
                    Student student = studentRepository.findById(request.getStudentId()).orElse(null);
                    
                    return TeamDTOConverter.convertToTeamJoinRequestDTO(request, teamName, student, null);
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取学生的所有申请
     */
    public List<TeamJoinRequestDTO> getStudentJoinRequests(Integer studentId) {
        List<TeamJoinRequest> requests = teamJoinRequestRepository.findByStudentIdOrderByRequestedAtDesc(studentId);
        return requests.stream()
                .map(request -> {
                    // 获取团队名称
                    String teamName = teamRepository.findById(request.getTeamId())
                            .map(Team::getTeamName)
                            .orElse("未知团队");
                    
                    return TeamDTOConverter.convertToTeamJoinRequestDTO(request, teamName);
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取待审核的申请
     */
    public List<TeamJoinRequest> getPendingRequests() {
        return teamJoinRequestRepository.findByStatusOrderByRequestedAtDesc("PENDING");
    }
    
    /**
     * 审核申请
     */
    public TeamJoinRequest reviewJoinRequest(Integer requestId, String status, String responseMessage, Integer responderId) {
        Optional<TeamJoinRequest> requestOpt = teamJoinRequestRepository.findById(requestId);
        if (!requestOpt.isPresent()) {
            throw new RuntimeException("申请不存在");
        }
        
        TeamJoinRequest request = requestOpt.get();
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("该申请已经被处理过了");
        }
        
        request.setStatus(status);
        request.setResponseMessage(responseMessage);
        request.setResponderId(responderId);
        request.setRespondedAt(LocalDateTime.now());
        
        // 如果审核通过，将学生添加到团队
        if ("APPROVED".equals(status)) {
            TeamMember teamMember = new TeamMember();
            teamMember.setId(new TeamMember.TeamMemberId(request.getStudentId(), request.getTeamId()));
            teamMember.setRole("无"); // 默认角色
            teamMemberRepository.save(teamMember);
            
            // 更新团队学生数量
            teamRepository.findById(request.getTeamId()).ifPresent(team -> {
                team.setStudentCount(team.getStudentCount() + 1);
                teamRepository.save(team);
            });
        }
        
        return teamJoinRequestRepository.save(request);
    }
    
    /**
     * 取消申请
     */
    public void cancelJoinRequest(Integer requestId, Integer studentId) {
        Optional<TeamJoinRequest> requestOpt = teamJoinRequestRepository.findById(requestId);
        if (!requestOpt.isPresent()) {
            throw new RuntimeException("申请不存在");
        }
        
        TeamJoinRequest request = requestOpt.get();
        if (!request.getStudentId().equals(studentId)) {
            throw new RuntimeException("您只能取消自己的申请");
        }
        
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("只能取消待审核的申请");
        }
        
        teamJoinRequestRepository.deleteById(requestId);
    }
    
    /**
     * 统计团队待审核申请数量
     */
    public Long countPendingRequestsByTeamId(Integer teamId) {
        return teamJoinRequestRepository.countPendingRequestsByTeamId(teamId);
    }
}
