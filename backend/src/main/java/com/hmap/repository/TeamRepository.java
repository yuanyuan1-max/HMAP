package com.hmap.repository;

import com.hmap.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 团队数据访问层
 */
@Repository
public interface TeamRepository extends JpaRepository<Team, Integer> {
    /*
     * 查找所有团队
     */
    List<Team> findAll();


    /**
     * 根据团队名称查找团队
     */
    Optional<Team> findByTeamName(String teamName);
    
    /**
     * 根据团队名称模糊查询
     */
    List<Team> findByTeamNameContaining(String teamName);
    
    /**
     * 根据学生ID查找该学生所属的所有团队
     */
    @Query(value = "SELECT t.* FROM Team t JOIN Team_Member tm ON t.id = tm.team_id WHERE tm.student_id = :studentId", nativeQuery = true)
    List<Team> findByStudentId(@Param("studentId") Integer studentId);
    
    /**
     * 根据教师ID查找该教师指导的所有团队
     */
    @Query(value = "SELECT t.* FROM Team t JOIN Teacher_Team tt ON t.id = tt.team_id WHERE tt.teacher_id = :teacherId", nativeQuery = true)
    List<Team> findByTeacherId(@Param("teacherId") Integer teacherId);
    
    /**
     * 检查团队名称是否存在
     */
    boolean existsByTeamName(String teamName);
    
    /**
     * 根据邀请码查找团队
     */
    Optional<Team> findByInviteCode(String inviteCode);
    
    /**
     * 查找所有可搜索的团队
     */
    List<Team> findByIsSearchableTrueOrderByCreatedAtDesc();
    
    /**
     * 根据团队名称模糊查询可搜索的团队
     */
    List<Team> findByTeamNameContainingAndIsSearchableTrueOrderByCreatedAtDesc(String teamName);
    
}
