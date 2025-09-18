package com.hmap.repository;

import com.hmap.entity.ProjectFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 项目文件数据访问层
 */
@Repository
public interface ProjectFileRepository extends JpaRepository<ProjectFile, Integer> {
    
    /**
     * 根据模块ID查找文件
     */
    List<ProjectFile> findByModuleId(Integer moduleId);
    
    /**
     * 根据项目ID查找文件
     */
    List<ProjectFile> findByProjectId(Integer projectId);
    
    /**
     * 根据上传者ID和类型查找文件
     */
    List<ProjectFile> findByUploaderIdAndUploaderType(Integer uploaderId, String uploaderType);
    
    
    /**
     * 根据文件名查找文件
     */
    List<ProjectFile> findByFileNameContaining(String fileName);
    
    /**
     * 根据文件类型查找文件
     */
    List<ProjectFile> findByFileType(String fileType);
    
    /**
     * 根据学生ID查找可访问的文件（通过团队关系）
     */
    @Query(value = "SELECT DISTINCT pf.* FROM Project_File pf " +
                   "LEFT JOIN Module m ON pf.module_id = m.id " +
                   "LEFT JOIN Project p ON pf.project_id = p.id " +
                   "LEFT JOIN Project p2 ON m.project_id = p2.id " +
                   "LEFT JOIN Team_Member tm1 ON p.team_id = tm1.team_id " +
                   "LEFT JOIN Team_Member tm2 ON p2.team_id = tm2.team_id " +
                   "WHERE tm1.student_id = :studentId OR tm2.student_id = :studentId", nativeQuery = true)
    List<ProjectFile> findByStudentId(@Param("studentId") Integer studentId);
    
    /**
     * 根据教师ID查找可访问的文件（通过团队关系）
     */
    @Query(value = "SELECT DISTINCT pf.* FROM Project_File pf " +
                   "LEFT JOIN Module m ON pf.module_id = m.id " +
                   "LEFT JOIN Project p ON pf.project_id = p.id " +
                   "LEFT JOIN Project p2 ON m.project_id = p2.id " +
                   "LEFT JOIN Teacher_Team tt1 ON p.team_id = tt1.team_id " +
                   "LEFT JOIN Teacher_Team tt2 ON p2.team_id = tt2.team_id " +
                   "WHERE tt1.teacher_id = :teacherId OR tt2.teacher_id = :teacherId", nativeQuery = true)
    List<ProjectFile> findByTeacherId(@Param("teacherId") Integer teacherId);
}
