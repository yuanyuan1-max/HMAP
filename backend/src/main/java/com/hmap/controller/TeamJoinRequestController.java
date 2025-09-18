package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.TeamJoinRequestDTO;
import com.hmap.entity.TeamJoinRequest;
import com.hmap.service.TeamJoinRequestService;
import com.hmap.service.TeamService;
import com.hmap.util.TeamDTOConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 团队加入申请控制器
 */
@RestController
@RequestMapping("/team-join-requests")
@CrossOrigin(origins = "*")
public class TeamJoinRequestController {
    
    private static final Logger logger = LoggerFactory.getLogger(TeamJoinRequestController.class);
    
    @Autowired
    private TeamJoinRequestService teamJoinRequestService;
    
    @Autowired
    private TeamService teamService;
    
    /**
     * 创建加入申请
     */
    @PostMapping
    public ApiResponse<TeamJoinRequestDTO> createJoinRequest(@RequestBody CreateJoinRequestRequest request) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            TeamJoinRequest joinRequest = teamJoinRequestService.createJoinRequest(
                request.getTeamId(), 
                currentUserId, 
                request.getRequestMessage()
            );
            
            TeamJoinRequestDTO dto = TeamDTOConverter.convertToTeamJoinRequestDTO(joinRequest);
            return ApiResponse.success("申请提交成功", dto);
        } catch (Exception e) {
            logger.error("创建加入申请失败", e);
            return ApiResponse.error("申请提交失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取团队的所有申请
     */
    @GetMapping("/team/{teamId}")
    public ApiResponse<List<TeamJoinRequestDTO>> getTeamJoinRequests(@PathVariable Integer teamId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 检查权限：只有CEO可以查看团队申请
            if (!teamService.canManageTeam(teamId, currentUserId)) {
                return ApiResponse.error("权限不足，只有CEO可以查看团队申请");
            }
            
            List<TeamJoinRequestDTO> requests = teamJoinRequestService.getTeamJoinRequests(teamId);
            return ApiResponse.success("获取申请列表成功", requests);
        } catch (Exception e) {
            logger.error("获取团队申请失败", e);
            return ApiResponse.error("获取申请列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学生的所有申请
     */
    @GetMapping("/my-requests")
    public ApiResponse<List<TeamJoinRequestDTO>> getMyJoinRequests() {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            List<TeamJoinRequestDTO> requests = teamJoinRequestService.getStudentJoinRequests(currentUserId);
            return ApiResponse.success("获取我的申请成功", requests);
        } catch (Exception e) {
            logger.error("获取我的申请失败", e);
            return ApiResponse.error("获取申请列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 审核申请
     */
    @PutMapping("/{requestId}/review")
    public ApiResponse<TeamJoinRequestDTO> reviewJoinRequest(
            @PathVariable Integer requestId,
            @RequestBody ReviewJoinRequestRequest request) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            // 这里需要检查当前用户是否有权限审核该申请
            // 暂时简化处理，后续需要根据申请所属团队来检查权限
            
            TeamJoinRequest joinRequest = teamJoinRequestService.reviewJoinRequest(
                requestId,
                request.getStatus(),
                request.getResponseMessage(),
                currentUserId
            );
            
            TeamJoinRequestDTO dto = TeamDTOConverter.convertToTeamJoinRequestDTO(joinRequest);
            return ApiResponse.success("审核完成", dto);
        } catch (Exception e) {
            logger.error("审核申请失败", e);
            return ApiResponse.error("审核失败: " + e.getMessage());
        }
    }
    
    /**
     * 取消申请
     */
    @DeleteMapping("/{requestId}")
    public ApiResponse<String> cancelJoinRequest(@PathVariable Integer requestId) {
        try {
            // 获取当前用户ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ApiResponse.error("用户未登录");
            }
            
            teamJoinRequestService.cancelJoinRequest(requestId, currentUserId);
            return ApiResponse.success("申请已取消");
        } catch (Exception e) {
            logger.error("取消申请失败", e);
            return ApiResponse.error("取消申请失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户ID
     */
    private Integer getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
                return null;
            }
            
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            
            // 解析用户名格式：USERTYPE_USERID
            if (username.contains("_")) {
                String[] parts = username.split("_");
                if (parts.length == 2) {
                    return Integer.parseInt(parts[1]);
                }
            }
            
            return null;
        } catch (Exception e) {
            logger.error("获取当前用户ID失败", e);
            return null;
        }
    }
    
    /**
     * 创建加入申请请求DTO
     */
    public static class CreateJoinRequestRequest {
        private Integer teamId;
        private String requestMessage;
        
        public Integer getTeamId() { return teamId; }
        public void setTeamId(Integer teamId) { this.teamId = teamId; }
        public String getRequestMessage() { return requestMessage; }
        public void setRequestMessage(String requestMessage) { this.requestMessage = requestMessage; }
    }
    
    /**
     * 审核申请请求DTO
     */
    public static class ReviewJoinRequestRequest {
        private String status;
        private String responseMessage;
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getResponseMessage() { return responseMessage; }
        public void setResponseMessage(String responseMessage) { this.responseMessage = responseMessage; }
    }
}
