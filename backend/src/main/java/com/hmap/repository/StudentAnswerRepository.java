package com.hmap.repository;

import com.hmap.entity.Student;
import com.hmap.entity.StudentAnswer;
import com.hmap.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Integer> {
    
    /**
     * 根据学生和题目查找答案
     */
    Optional<StudentAnswer> findByStudentAndQuestion(Student student, Question question);
    
    /**
     * 根据学生ID和题目ID查找答案
     */
    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.student.id = :studentId AND sa.question.id = :questionId")
    Optional<StudentAnswer> findByStudentIdAndQuestionId(@Param("studentId") Integer studentId, @Param("questionId") Integer questionId);
    
    /**
     * 获取学生的所有答案
     */
    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.student = :student ORDER BY sa.answerTime ASC")
    List<StudentAnswer> findByStudentOrderByAnswerTime(@Param("student") Student student);
    
    /**
     * 根据学生ID获取所有答案
     */
    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.student.id = :studentId ORDER BY sa.answerTime ASC")
    List<StudentAnswer> findByStudentIdOrderByAnswerTime(@Param("studentId") Integer studentId);
    
    /**
     * 检查学生是否已回答某个模块的所有必答题
     */
    @Query("SELECT COUNT(q) FROM Question q WHERE q.questionModule.id = :moduleId AND q.isRequired = true " +
           "AND q.id NOT IN (SELECT sa.question.id FROM StudentAnswer sa WHERE sa.student.id = :studentId)")
    Long countUnansweredRequiredQuestions(@Param("studentId") Integer studentId, @Param("moduleId") Integer moduleId);
}
