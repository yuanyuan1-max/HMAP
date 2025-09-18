package com.hmap.repository;

import com.hmap.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 教师数据访问层
 */
@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Integer> {
    
    /**
     * 根据用户名查找教师
     */
    Optional<Teacher> findByUsername(String username);
    
    /**
     * 根据工号查找教师
     */
    Optional<Teacher> findByTeacherNo(String teacherNo);
    
    /**
     * 根据教师姓名查找教师
     */
    List<Teacher> findByNameContaining(String name);
    
    /**
     * 根据团队ID查找该团队的所有指导老师
     */
    @Query(value = "SELECT t.* FROM Teacher t JOIN Teacher_Team tt ON t.id = tt.teacher_id WHERE tt.team_id = :teamId", nativeQuery = true)
    List<Teacher> findByTeamId(@Param("teamId") Integer teamId);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查工号是否存在
     */
    boolean existsByTeacherNo(String teacherNo);
}
