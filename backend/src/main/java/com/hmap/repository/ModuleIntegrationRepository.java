package com.hmap.repository;

import com.hmap.entity.ModuleIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 模块整合Repository
 */
@Repository
public interface ModuleIntegrationRepository extends JpaRepository<ModuleIntegration, Integer> {
    
    /**
     * 根据项目ID查找整合记录
     */
    List<ModuleIntegration> findByProjectIdOrderByCreatedAtDesc(Integer projectId);
    
    /**
     * 根据创建者ID查找整合记录
     */
    List<ModuleIntegration> findByCreatorIdOrderByCreatedAtDesc(Integer creatorId);
    
    /**
     * 根据状态查找整合记录
     */
    List<ModuleIntegration> findByStatusOrderByCreatedAtDesc(String status);
    
    /**
     * 根据项目ID和状态查找整合记录
     */
    List<ModuleIntegration> findByProjectIdAndStatusOrderByCreatedAtDesc(Integer projectId, String status);
    
    /**
     * 查找项目的最新整合版本
     */
    @Query("SELECT mi FROM ModuleIntegration mi WHERE mi.projectId = :projectId ORDER BY mi.version DESC")
    List<ModuleIntegration> findLatestByProjectId(@Param("projectId") Integer projectId);
    
    /**
     * 查找项目的已发布整合记录
     */
    @Query("SELECT mi FROM ModuleIntegration mi WHERE mi.projectId = :projectId AND mi.status = 'PUBLISHED' ORDER BY mi.version DESC")
    List<ModuleIntegration> findPublishedByProjectId(@Param("projectId") Integer projectId);
}
