package com.hmap.repository;

import com.hmap.entity.Student;
import com.hmap.entity.StudentModuleProgress;
import com.hmap.entity.QuestionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentModuleProgressRepository extends JpaRepository<StudentModuleProgress, Integer> {
    
    /**
     * 根据学生和模块查找进度
     */
    Optional<StudentModuleProgress> findByStudentAndQuestionModule(Student student, QuestionModule questionModule);
    
    /**
     * 根据学生ID和模块ID查找进度
     */
    @Query("SELECT smp FROM StudentModuleProgress smp WHERE smp.student.id = :studentId AND smp.questionModule.id = :moduleId")
    Optional<StudentModuleProgress> findByStudentIdAndModuleId(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId);
    
    /**
     * 获取学生的所有模块进度
     */
    @Query("SELECT smp FROM StudentModuleProgress smp WHERE smp.student = :student ORDER BY smp.questionModule.moduleOrder ASC")
    List<StudentModuleProgress> findByStudentOrderByModuleOrder(@Param("student") Student student);
    
    /**
     * 根据学生ID获取所有模块进度
     */
    @Query("SELECT smp FROM StudentModuleProgress smp WHERE smp.student.id = :studentId ORDER BY smp.questionModule.moduleOrder ASC")
    List<StudentModuleProgress> findByStudentIdOrderByModuleOrder(@Param("studentId") Integer studentId);
    
    /**
     * 检查学生是否完成了某个模块
     */
    @Query("SELECT smp.isCompleted FROM StudentModuleProgress smp WHERE smp.student.id = :studentId AND smp.questionModule.id = :moduleId")
    Optional<Boolean> isModuleCompleted(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId);
    
    /**
     * 获取学生已完成的模块数量
     */
    @Query("SELECT COUNT(smp) FROM StudentModuleProgress smp WHERE smp.student.id = :studentId AND smp.isCompleted = true")
    Long countCompletedModulesByStudentId(@Param("studentId") Integer studentId);
}
