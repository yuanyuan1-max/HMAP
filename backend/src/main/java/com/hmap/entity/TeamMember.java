package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 团队成员关系实体类
 */
@Entity
@Table(name = "Team_Member")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamMember implements Serializable {
    
    @EmbeddedId
    private TeamMemberId id;
    
    @Column(name = "role", nullable = false, length = 50)
    @NotBlank(message = "职位不能为空")
    private String role;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", insertable = false, updatable = false)
    private Team team;
    
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamMemberId implements Serializable {
        
        @Column(name = "student_id")
        private Integer studentId;
        
        @Column(name = "team_id")
        private Integer teamId;
    }
}
