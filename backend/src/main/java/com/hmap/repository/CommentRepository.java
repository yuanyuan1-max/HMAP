package com.hmap.repository;

import com.hmap.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 评论数据访问层
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {
    
    /**
     * 根据教师ID查找该教师发表的所有评论
     */
    List<Comment> findByTeacherId(Integer teacherId);
    
    /**
     * 根据项目ID查找该项目的所有评论
     */
    List<Comment> findByProjectId(Integer projectId);
    
    /**
     * 根据模块ID查找该模块的所有评论
     */
    List<Comment> findByModuleId(Integer moduleId);
    
    /**
     * 根据教师ID和项目ID查找评论
     */
    List<Comment> findByTeacherIdAndProjectId(Integer teacherId, Integer projectId);
    
    /**
     * 根据教师ID和模块ID查找评论
     */
    List<Comment> findByTeacherIdAndModuleId(Integer teacherId, Integer moduleId);
    
    /**
     * 根据学生ID查找该学生可以查看的所有评论（通过团队关系）
     */
    @Query(value = "SELECT DISTINCT c.* FROM Comment c " +
                   "LEFT JOIN Project p ON c.project_id = p.id " +
                   "LEFT JOIN Module m ON c.module_id = m.id " +
                   "LEFT JOIN Project p2 ON m.project_id = p2.id " +
                   "LEFT JOIN Team_Member tm1 ON p.team_id = tm1.team_id " +
                   "LEFT JOIN Team_Member tm2 ON p2.team_id = tm2.team_id " +
                   "WHERE tm1.student_id = :studentId OR tm2.student_id = :studentId", nativeQuery = true)
    List<Comment> findByStudentId(@Param("studentId") Integer studentId);
}
