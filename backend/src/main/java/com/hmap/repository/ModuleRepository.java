package com.hmap.repository;

import com.hmap.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 模块数据访问层
 */
@Repository
public interface ModuleRepository extends JpaRepository<Module, Integer> {
    
    /**
     * 根据项目ID查找该项目的所有模块
     */
    List<Module> findByProjectId(Integer projectId);
    
    /**
     * 根据负责学生ID查找该学生负责的所有模块
     */
    List<Module> findByResponsibleStudentId(Integer responsibleStudentId);
    
    /**
     * 根据模块名称查找模块
     */
    Optional<Module> findByModuleName(String moduleName);
    
    /**
     * 根据模块名称模糊查询
     */
    List<Module> findByModuleNameContaining(String moduleName);
    
    /**
     * 根据学生ID查找该学生可以查看的所有模块（通过团队关系）
     */
    @Query(value = "SELECT DISTINCT m.* FROM Module m " +
                   "JOIN Project p ON m.project_id = p.id " +
                   "JOIN Team t ON p.team_id = t.id " +
                   "JOIN Team_Member tm ON t.id = tm.team_id " +
                   "WHERE tm.student_id = :studentId", nativeQuery = true)
    List<Module> findByStudentId(@Param("studentId") Integer studentId);
    
    /**
     * 根据教师ID查找该教师可以查看的所有模块（通过团队关系）
     */
    @Query(value = "SELECT DISTINCT m.* FROM Module m " +
                   "JOIN Project p ON m.project_id = p.id " +
                   "JOIN Team t ON p.team_id = t.id " +
                   "JOIN Teacher_Team tt ON t.id = tt.team_id " +
                   "WHERE tt.teacher_id = :teacherId", nativeQuery = true)
    List<Module> findByTeacherId(@Param("teacherId") Integer teacherId);
    
    /**
     * 根据团队ID查找该团队的所有模块（通过项目关系）
     */
    @Query(value = "SELECT DISTINCT m.* FROM Module m " +
                   "JOIN Project p ON m.project_id = p.id " +
                   "WHERE p.team_id = :teamId", nativeQuery = true)
    List<Module> findByTeamId(@Param("teamId") Integer teamId);
    
    /**
     * 检查模块名称在项目中是否存在
     */
    boolean existsByModuleNameAndProjectId(String moduleName, Integer projectId);
}
