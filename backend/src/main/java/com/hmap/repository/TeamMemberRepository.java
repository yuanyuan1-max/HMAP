package com.hmap.repository;

import com.hmap.entity.TeamMember;
import com.hmap.entity.TeamMember.TeamMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 团队成员关系数据访问层
 */
@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId> {
    
    /**
     * 根据学生ID查找该学生的所有团队成员关系
     */
    List<TeamMember> findByIdStudentId(Integer studentId);
    
    /**
     * 根据团队ID查找该团队的所有成员关系
     */
    List<TeamMember> findByIdTeamId(Integer teamId);
    
    /**
     * 根据学生ID和团队ID查找特定的团队成员关系
     */
    Optional<TeamMember> findByIdStudentIdAndIdTeamId(Integer studentId, Integer teamId);
    
    /**
     * 根据团队ID和职位查找成员
     */
    List<TeamMember> findByIdTeamIdAndRole(Integer teamId, String role);
    
    /**
     * 检查学生是否在指定团队中
     */
    boolean existsByIdStudentIdAndIdTeamId(Integer studentId, Integer teamId);
    
    /**
     * 删除学生与团队的关系
     */
    void deleteByIdStudentIdAndIdTeamId(Integer studentId, Integer teamId);
    
    /**
     * 统计团队成员数量
     */
    Long countByIdTeamId(Integer teamId);
    
    /**
     * 检查团队中是否存在指定学生
     */
    boolean existsByIdTeamIdAndIdStudentId(Integer teamId, Integer studentId);
    
    /**
     * 删除团队的所有成员关系
     */
    @Modifying
    @Query("DELETE FROM TeamMember tm WHERE tm.id.teamId = :teamId")
    void deleteByIdTeamId(@Param("teamId") Integer teamId);
}
