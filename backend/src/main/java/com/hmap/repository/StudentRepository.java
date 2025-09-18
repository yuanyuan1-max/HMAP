package com.hmap.repository;

import com.hmap.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 学生数据访问层
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    
    /**
     * 根据用户名查找学生
     */
    Optional<Student> findByUsername(String username);
    
    /**
     * 根据学号查找学生
     */
    Optional<Student> findByStdno(String stdno);
    
    /**
     * 根据真实姓名查找学生
     */
    List<Student> findByRealNameContaining(String realName);
    
    /**
     * 根据团队ID查找该团队的所有学生
     */
    @Query(value = "SELECT s.* FROM Student s JOIN Team_Member tm ON s.id = tm.student_id WHERE tm.team_id = :teamId", nativeQuery = true)
    List<Student> findByTeamId(@Param("teamId") Integer teamId);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查学号是否存在
     */
    boolean existsByStdno(String stdno);
}
