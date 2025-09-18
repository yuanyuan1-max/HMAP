package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

/**
 * 团队加入申请实体类
 */
@Entity
@Table(name = "team_join_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class TeamJoinRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "team_id", nullable = false)
    @NotNull(message = "团队ID不能为空")
    private Integer teamId;
    
    @Column(name = "student_id", nullable = false)
    @NotNull(message = "学生ID不能为空")
    private Integer studentId;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED
    
    @Column(name = "request_message", length = 500)
    private String requestMessage;
    
    @Column(name = "response_message", length = 500)
    private String responseMessage;
    
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;
    
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;
    
    @Column(name = "responder_id")
    private Integer responderId; // CEO的ID
    
    @PrePersist
    protected void onCreate() {
        requestedAt = LocalDateTime.now();
    }
}
