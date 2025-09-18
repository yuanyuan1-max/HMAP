package com.hmap.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 教师-团队关系实体类
 */
@Entity
@Table(name = "Teacher_Team")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeacherTeam implements Serializable {
    
    @EmbeddedId
    private TeacherTeamId id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", insertable = false, updatable = false)
    private Teacher teacher;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", insertable = false, updatable = false)
    private Team team;
    
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeacherTeamId implements Serializable {
        
        @Column(name = "teacher_id")
        private Integer teacherId;
        
        @Column(name = "team_id")
        private Integer teamId;
    }
}
