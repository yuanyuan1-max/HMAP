package com.hmap.repository;

import com.hmap.entity.ModuleTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 模块模板Repository
 */
@Repository
public interface ModuleTemplateRepository extends JpaRepository<ModuleTemplate, Integer> {
    
    /**
     * 根据角色查找模板
     */
    List<ModuleTemplate> findByRoleAndIsActiveTrueOrderByCreatedAtDesc(String role);
    
    /**
     * 查找所有启用的模板
     */
    List<ModuleTemplate> findByIsActiveTrueOrderByRoleAscCreatedAtDesc();
    
    /**
     * 根据角色和模板名称查找
     */
    Optional<ModuleTemplate> findByRoleAndTemplateNameAndIsActiveTrue(String role, String templateName);
    
    /**
     * 检查角色是否有默认模板
     */
    @Query("SELECT COUNT(mt) > 0 FROM ModuleTemplate mt WHERE mt.role = :role AND mt.isActive = true")
    boolean existsByRoleAndIsActiveTrue(@Param("role") String role);
}
