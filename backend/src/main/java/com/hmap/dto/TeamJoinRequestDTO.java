package com.hmap.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 团队加入申请DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamJoinRequestDTO {
    
    private Integer id;
    private Integer teamId;
    private String teamName;
    private Integer studentId;
    private String studentName;
    private String studentStdno;
    private String status;
    private String requestMessage;
    private String responseMessage;
    private LocalDateTime requestedAt;
    private LocalDateTime respondedAt;
    private Integer responderId;
    private String responderName;
}
