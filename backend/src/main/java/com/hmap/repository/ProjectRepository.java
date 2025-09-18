package com.hmap.repository;

import com.hmap.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目数据访问层
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
    
    /**
     * 根据项目名称查找项目
     */
    Optional<Project> findByProjectName(String projectName);
    
    /**
     * 根据团队ID查找该团队的所有项目
     */
    List<Project> findByTeamId(Integer teamId);
    
    /**
     * 根据比赛类型查找项目
     */
    List<Project> findByCompetitionType(String competitionType);
    
    /**
     * 根据项目名称模糊查询
     */
    List<Project> findByProjectNameContaining(String projectName);
    
    /**
     * 根据学生ID查找该学生参与的所有项目（通过团队关系）
     */
    @Query(value = "SELECT p.* FROM Project p JOIN Team t ON p.team_id = t.id JOIN Team_Member tm ON t.id = tm.team_id WHERE tm.student_id = :studentId", nativeQuery = true)
    List<Project> findByStudentId(@Param("studentId") Integer studentId);
    
    /**
     * 根据教师ID查找该教师可以查看的所有项目（通过团队关系）
     */
    @Query(value = "SELECT p.* FROM Project p JOIN Team t ON p.team_id = t.id JOIN Teacher_Team tt ON t.id = tt.team_id WHERE tt.teacher_id = :teacherId", nativeQuery = true)
    List<Project> findByTeacherId(@Param("teacherId") Integer teacherId);
    
    /**
     * 检查项目名称在团队中是否存在
     */
    boolean existsByProjectNameAndTeamId(String projectName, Integer teamId);
    
    /**
     * 统计团队的项目数量
     */
    Long countByTeamId(Integer teamId);
    
}
