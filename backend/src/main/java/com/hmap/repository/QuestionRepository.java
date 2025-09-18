package com.hmap.repository;

import com.hmap.entity.Question;
import com.hmap.entity.QuestionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    
    /**
     * 根据模块获取所有题目，按顺序排列
     */
    @Query("SELECT q FROM Question q WHERE q.questionModule = :module ORDER BY q.questionOrder ASC")
    List<Question> findByQuestionModuleOrderByQuestionOrder(@Param("module") QuestionModule module);
    
    /**
     * 根据模块ID获取所有题目，按顺序排列
     */
    @Query("SELECT q FROM Question q WHERE q.questionModule.id = :moduleId ORDER BY q.questionOrder ASC")
    List<Question> findByModuleIdOrderByQuestionOrder(@Param("moduleId") Integer moduleId);
    
    /**
     * 获取必答题
     */
    @Query("SELECT q FROM Question q WHERE q.questionModule = :module AND q.isRequired = true ORDER BY q.questionOrder ASC")
    List<Question> findRequiredQuestionsByModule(@Param("module") QuestionModule module);
    
    /**
     * 根据模块ID和关卡编号获取题目，按顺序排列
     */
    @Query("SELECT q FROM Question q WHERE q.questionModule.id = :moduleId AND q.levelNumber = :levelNumber ORDER BY q.questionOrder ASC")
    List<Question> findByModuleIdAndLevelNumberOrderByQuestionOrder(@Param("moduleId") Integer moduleId, @Param("levelNumber") Integer levelNumber);
}
