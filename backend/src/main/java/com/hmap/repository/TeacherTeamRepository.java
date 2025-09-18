package com.hmap.repository;

import com.hmap.entity.TeacherTeam;
import com.hmap.entity.TeacherTeam.TeacherTeamId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 教师-团队关系数据访问层
 */
@Repository
public interface TeacherTeamRepository extends JpaRepository<TeacherTeam, TeacherTeamId> {
    
    /**
     * 根据教师ID查找该教师指导的所有团队关系
     */
    List<TeacherTeam> findByIdTeacherId(Integer teacherId);
    
    /**
     * 根据团队ID查找该团队的所有指导老师关系
     */
    List<TeacherTeam> findByIdTeamId(Integer teamId);
    
    /**
     * 根据教师ID和团队ID查找特定的指导关系
     */
    Optional<TeacherTeam> findByIdTeacherIdAndIdTeamId(Integer teacherId, Integer teamId);
    
    /**
     * 检查教师是否指导指定团队
     */
    boolean existsByIdTeacherIdAndIdTeamId(Integer teacherId, Integer teamId);
    
    /**
     * 删除教师与团队的关系
     */
    void deleteByIdTeacherIdAndIdTeamId(Integer teacherId, Integer teamId);
    
    /**
     * 统计团队教师数量
     */
    Long countByIdTeamId(Integer teamId);
    
    /**
     * 删除团队的所有教师关系
     */
    @Modifying
    @Query("DELETE FROM TeacherTeam tt WHERE tt.id.teamId = :teamId")
    void deleteByIdTeamId(@Param("teamId") Integer teamId);
}
