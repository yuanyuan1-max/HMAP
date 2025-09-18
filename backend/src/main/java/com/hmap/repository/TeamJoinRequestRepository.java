package com.hmap.repository;

import com.hmap.entity.TeamJoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 团队加入申请Repository
 */
@Repository
public interface TeamJoinRequestRepository extends JpaRepository<TeamJoinRequest, Integer> {
    
    /**
     * 根据团队ID查找所有申请
     */
    List<TeamJoinRequest> findByTeamIdOrderByRequestedAtDesc(Integer teamId);
    
    /**
     * 根据学生ID查找所有申请
     */
    List<TeamJoinRequest> findByStudentIdOrderByRequestedAtDesc(Integer studentId);
    
    /**
     * 根据状态查找申请
     */
    List<TeamJoinRequest> findByStatusOrderByRequestedAtDesc(String status);
    
    /**
     * 查找特定团队和学生的待审核申请
     */
    Optional<TeamJoinRequest> findByTeamIdAndStudentIdAndStatus(Integer teamId, Integer studentId, String status);
    
    /**
     * 统计团队待审核申请数量
     */
    @Query("SELECT COUNT(r) FROM TeamJoinRequest r WHERE r.teamId = :teamId AND r.status = 'PENDING'")
    Long countPendingRequestsByTeamId(@Param("teamId") Integer teamId);
    
    /**
     * 查找团队中特定学生的所有申请
     */
    List<TeamJoinRequest> findByTeamIdAndStudentIdOrderByRequestedAtDesc(Integer teamId, Integer studentId);
}
