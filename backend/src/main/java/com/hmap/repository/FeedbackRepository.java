package com.hmap.repository;

import com.hmap.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    // 根据用户ID查找反馈
    List<Feedback> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // 根据状态查找反馈
    List<Feedback> findByStatusOrderByCreatedAtDesc(String status);
    
    // 根据优先级查找反馈
    List<Feedback> findByPriorityOrderByCreatedAtDesc(String priority);
    
    // 根据类型查找反馈
    List<Feedback> findByTypeOrderByCreatedAtDesc(String type);
    
    // 查找指定时间范围内的反馈
    @Query("SELECT f FROM Feedback f WHERE f.createdAt BETWEEN :startDate AND :endDate ORDER BY f.createdAt DESC")
    List<Feedback> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);
    
    // 统计各状态反馈数量
    @Query("SELECT f.status, COUNT(f) FROM Feedback f GROUP BY f.status")
    List<Object[]> countByStatus();
    
    // 统计各类型反馈数量
    @Query("SELECT f.type, COUNT(f) FROM Feedback f GROUP BY f.type")
    List<Object[]> countByType();
    
    // 统计各优先级反馈数量
    @Query("SELECT f.priority, COUNT(f) FROM Feedback f GROUP BY f.priority")
    List<Object[]> countByPriority();
}
