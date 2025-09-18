package com.hmap.repository;

import com.hmap.entity.StudentLevelProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentLevelProgressRepository extends JpaRepository<StudentLevelProgress, Integer> {
    
    /**
     * 根据学生ID和模块ID查找关卡进度
     */
    List<StudentLevelProgress> findByStudentIdAndQuestionModuleId(Integer studentId, Integer moduleId);
    
    /**
     * 根据学生ID、模块ID和关卡编号查找特定关卡进度
     */
    Optional<StudentLevelProgress> findByStudentIdAndQuestionModuleIdAndLevelNumber(
        Integer studentId, Integer moduleId, Integer levelNumber);
    
    /**
     * 检查学生是否完成了特定关卡
     */
    @Query("SELECT slp.isCompleted FROM StudentLevelProgress slp WHERE slp.student.id = :studentId AND slp.questionModule.id = :moduleId AND slp.levelNumber = :levelNumber")
    Boolean isLevelCompleted(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId, @Param("levelNumber") Integer levelNumber);
    
    /**
     * 检查学生是否解锁了特定关卡
     */
    @Query("SELECT slp.isUnlocked FROM StudentLevelProgress slp WHERE slp.student.id = :studentId AND slp.questionModule.id = :moduleId AND slp.levelNumber = :levelNumber")
    Boolean isLevelUnlocked(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId, @Param("levelNumber") Integer levelNumber);
    
    /**
     * 获取学生已解锁的最高关卡
     */
    @Query("SELECT MAX(slp.levelNumber) FROM StudentLevelProgress slp WHERE slp.student.id = :studentId AND slp.questionModule.id = :moduleId AND slp.isUnlocked = true")
    Integer getMaxUnlockedLevel(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId);
    
    /**
     * 获取学生已完成的最高关卡
     */
    @Query("SELECT MAX(slp.levelNumber) FROM StudentLevelProgress slp WHERE slp.student.id = :studentId AND slp.questionModule.id = :moduleId AND slp.isCompleted = true")
    Integer getMaxCompletedLevel(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId);
}
