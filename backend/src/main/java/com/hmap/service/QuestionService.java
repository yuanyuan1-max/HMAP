package com.hmap.service;

import com.hmap.dto.QuestionDTO;
import com.hmap.dto.QuestionModuleDTO;
import com.hmap.dto.StudentLevelProgressDTO;
import com.hmap.entity.Question;
import com.hmap.entity.QuestionModule;
import com.hmap.entity.Student;
import com.hmap.entity.StudentAnswer;
import com.hmap.entity.StudentModuleProgress;
import com.hmap.entity.StudentLevelProgress;
import com.hmap.repository.QuestionModuleRepository;
import com.hmap.repository.QuestionRepository;
import com.hmap.repository.StudentAnswerRepository;
import com.hmap.repository.StudentModuleProgressRepository;
import com.hmap.repository.StudentLevelProgressRepository;
import com.hmap.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionService {
    
    @Autowired
    private QuestionModuleRepository questionModuleRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private StudentAnswerRepository studentAnswerRepository;
    
    @Autowired
    private StudentModuleProgressRepository studentModuleProgressRepository;
    
    @Autowired
    private StudentLevelProgressRepository studentLevelProgressRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    /**
     * 获取所有题目模块
     */
    public List<QuestionModuleDTO> getAllQuestionModules() {
        List<QuestionModule> modules = questionModuleRepository.findAllOrderByModuleOrder();
        return modules.stream()
                .map(this::convertToQuestionModuleDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取学生的题目模块进度
     */
    public List<QuestionModuleDTO> getStudentQuestionModules(Integer studentId) {
        List<QuestionModule> modules = questionModuleRepository.findAllOrderByModuleOrder();
        return modules.stream()
                .map(module -> convertToQuestionModuleDTOWithProgress(module, studentId))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取指定模块的题目
     */
    public List<QuestionDTO> getQuestionsByModuleId(Integer moduleId, Integer studentId) {
        Optional<QuestionModule> moduleOpt = questionModuleRepository.findById(moduleId);
        if (!moduleOpt.isPresent()) {
            throw new RuntimeException("模块不存在");
        }
        
        List<Question> questions = questionRepository.findByModuleIdOrderByQuestionOrder(moduleId);
        return questions.stream()
                .map(question -> convertToQuestionDTOWithAnswer(question, studentId))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取指定关卡的题目
     */
    public List<QuestionDTO> getQuestionsByLevel(Integer moduleId, Integer levelNumber, Integer studentId) {
        // 检查关卡是否解锁
        if (!isLevelUnlocked(studentId, moduleId, levelNumber)) {
            throw new RuntimeException("关卡未解锁，请先完成前面的关卡");
        }
        
        List<Question> questions = questionRepository.findByModuleIdAndLevelNumberOrderByQuestionOrder(moduleId, levelNumber);
        return questions.stream()
                .map(question -> convertToQuestionDTOWithAnswer(question, studentId))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取学生的关卡进度
     */
    public List<StudentLevelProgressDTO> getStudentLevelProgress(Integer studentId, Integer moduleId) {
        // 先检查是否有关卡进度记录
        List<StudentLevelProgress> existingProgress = studentLevelProgressRepository.findByStudentIdAndQuestionModuleId(studentId, moduleId);
        
        // 如果没有记录，自动初始化关卡进度
        if (existingProgress.isEmpty()) {
            initializeStudentLevelProgress(studentId, moduleId);
            existingProgress = studentLevelProgressRepository.findByStudentIdAndQuestionModuleId(studentId, moduleId);
        }
        
        // 转换为DTO避免循环引用
        return existingProgress.stream()
                .map(this::convertToStudentLevelProgressDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * 初始化学生关卡进度
     */
    private void initializeStudentLevelProgress(Integer studentId, Integer moduleId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        Optional<QuestionModule> moduleOpt = questionModuleRepository.findById(moduleId);
        
        if (studentOpt.isPresent() && moduleOpt.isPresent()) {
            Student student = studentOpt.get();
            QuestionModule module = moduleOpt.get();
            
            // 为每个关卡创建进度记录
            for (int level = 1; level <= 7; level++) {
                StudentLevelProgress progress = new StudentLevelProgress(
                    student, 
                    module, 
                    level
                );
                studentLevelProgressRepository.save(progress);
            }
        }
    }
    
    /**
     * 检查关卡是否解锁
     */
    public boolean isLevelUnlocked(Integer studentId, Integer moduleId, Integer levelNumber) {
        if (levelNumber == 1) {
            return true; // 第1关默认解锁
        }
        
        // 检查前一关是否完成
        Integer maxCompletedLevel = studentLevelProgressRepository.getMaxCompletedLevel(studentId, moduleId);
        return maxCompletedLevel != null && maxCompletedLevel >= levelNumber - 1;
    }
    
    /**
     * 提交答案
     */
    public void submitAnswer(Integer studentId, Integer questionId, String answerContent) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (!studentOpt.isPresent()) {
            throw new RuntimeException("学生不存在");
        }
        
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (!questionOpt.isPresent()) {
            throw new RuntimeException("题目不存在");
        }
        
        Student student = studentOpt.get();
        Question question = questionOpt.get();
        
        // 查找或创建答案记录
        Optional<StudentAnswer> existingAnswer = studentAnswerRepository.findByStudentAndQuestion(student, question);
        StudentAnswer answer;
        
        if (existingAnswer.isPresent()) {
            answer = existingAnswer.get();
            answer.setAnswerContent(answerContent);
            answer.setAnswerTime(java.time.LocalDateTime.now());
        } else {
            answer = new StudentAnswer(student, question, answerContent);
        }
        
        studentAnswerRepository.save(answer);
        
        // 检查关卡是否完成
        checkAndUpdateLevelProgress(studentId, question.getQuestionModule().getId(), question.getLevelNumber());
        
        // 检查模块是否完成
        checkAndUpdateModuleProgress(studentId, question.getQuestionModule().getId());
    }
    
    /**
     * 检查学生是否可以创建项目（是否完成了所有必答模块）
     */
    public boolean canCreateProject(Integer studentId) {
        List<QuestionModule> modules = questionModuleRepository.findAllOrderByModuleOrder();
        
        for (QuestionModule module : modules) {
            // 检查是否有必答题未完成
            Long unansweredCount = studentAnswerRepository.countUnansweredRequiredQuestions(studentId, module.getId());
            if (unansweredCount > 0) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 获取学生的完成进度
     */
    public int getStudentProgressPercentage(Integer studentId) {
        List<QuestionModule> modules = questionModuleRepository.findAllOrderByModuleOrder();
        if (modules.isEmpty()) {
            return 100;
        }
        
        int completedModules = 0;
        for (QuestionModule module : modules) {
            Long unansweredCount = studentAnswerRepository.countUnansweredRequiredQuestions(studentId, module.getId());
            if (unansweredCount == 0) {
                completedModules++;
            }
        }
        
        return (completedModules * 100) / modules.size();
    }
    
    /**
     * 检查并更新关卡完成状态
     */
    private void checkAndUpdateLevelProgress(Integer studentId, Integer moduleId, Integer levelNumber) {
        // 检查该关卡的所有必答题是否都已完成
        List<Question> levelQuestions = questionRepository.findByModuleIdAndLevelNumberOrderByQuestionOrder(moduleId, levelNumber);
        boolean allRequiredAnswered = levelQuestions.stream()
                .filter(Question::getIsRequired)
                .allMatch(q -> studentAnswerRepository.findByStudentIdAndQuestionId(studentId, q.getId()).isPresent());
        
        if (allRequiredAnswered) {
            // 关卡完成，更新进度
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            Optional<QuestionModule> moduleOpt = questionModuleRepository.findById(moduleId);
            
            if (studentOpt.isPresent() && moduleOpt.isPresent()) {
                Optional<StudentLevelProgress> progressOpt = studentLevelProgressRepository
                        .findByStudentIdAndQuestionModuleIdAndLevelNumber(studentId, moduleId, levelNumber);
                
                StudentLevelProgress progress;
                if (progressOpt.isPresent()) {
                    progress = progressOpt.get();
                } else {
                    progress = new StudentLevelProgress(studentOpt.get(), moduleOpt.get(), levelNumber);
                }
                
                progress.setIsCompleted(true);
                studentLevelProgressRepository.save(progress);
                
                // 解锁下一关
                unlockNextLevel(studentId, moduleId, levelNumber);
            }
        }
    }
    
    /**
     * 解锁下一关
     */
    private void unlockNextLevel(Integer studentId, Integer moduleId, Integer completedLevel) {
        Integer nextLevel = completedLevel + 1;
        
        // 检查下一关是否存在
        List<Question> nextLevelQuestions = questionRepository.findByModuleIdAndLevelNumberOrderByQuestionOrder(moduleId, nextLevel);
        if (!nextLevelQuestions.isEmpty()) {
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            Optional<QuestionModule> moduleOpt = questionModuleRepository.findById(moduleId);
            
            if (studentOpt.isPresent() && moduleOpt.isPresent()) {
                Optional<StudentLevelProgress> progressOpt = studentLevelProgressRepository
                        .findByStudentIdAndQuestionModuleIdAndLevelNumber(studentId, moduleId, nextLevel);
                
                StudentLevelProgress progress;
                if (progressOpt.isPresent()) {
                    progress = progressOpt.get();
                } else {
                    progress = new StudentLevelProgress(studentOpt.get(), moduleOpt.get(), nextLevel);
                }
                
                progress.setIsUnlocked(true);
                studentLevelProgressRepository.save(progress);
            }
        }
    }
    
    /**
     * 检查并更新模块完成状态
     */
    private void checkAndUpdateModuleProgress(Integer studentId, Integer moduleId) {
        // 检查是否还有未完成的必答题
        Long unansweredCount = studentAnswerRepository.countUnansweredRequiredQuestions(studentId, moduleId);
        
        if (unansweredCount == 0) {
            // 所有必答题都已完成，标记模块为完成
            Optional<Student> studentOpt = studentRepository.findById(studentId);
            Optional<QuestionModule> moduleOpt = questionModuleRepository.findById(moduleId);
            
            if (studentOpt.isPresent() && moduleOpt.isPresent()) {
                Optional<StudentModuleProgress> progressOpt = studentModuleProgressRepository
                        .findByStudentIdAndModuleId(studentId, moduleId);
                
                StudentModuleProgress progress;
                if (progressOpt.isPresent()) {
                    progress = progressOpt.get();
                } else {
                    progress = new StudentModuleProgress(studentOpt.get(), moduleOpt.get());
                }
                
                progress.setIsCompleted(true);
                studentModuleProgressRepository.save(progress);
            }
        }
    }
    
    /**
     * 转换为QuestionModuleDTO
     */
    private QuestionModuleDTO convertToQuestionModuleDTO(QuestionModule module) {
        QuestionModuleDTO dto = new QuestionModuleDTO();
        dto.setId(module.getId());
        dto.setModuleName(module.getModuleName());
        dto.setModuleOrder(module.getModuleOrder());
        dto.setDescription(module.getDescription());
        dto.setCreatedAt(module.getCreatedAt());
        return dto;
    }
    
    /**
     * 转换为带进度的QuestionModuleDTO
     */
    private QuestionModuleDTO convertToQuestionModuleDTOWithProgress(QuestionModule module, Integer studentId) {
        QuestionModuleDTO dto = convertToQuestionModuleDTO(module);
        
        // 检查模块是否完成
        Long unansweredCount = studentAnswerRepository.countUnansweredRequiredQuestions(studentId, module.getId());
        dto.setIsCompleted(unansweredCount == 0);
        
        // 计算完成题目数
        List<Question> allQuestions = questionRepository.findByModuleIdOrderByQuestionOrder(module.getId());
        List<Question> answeredQuestions = allQuestions.stream()
                .filter(q -> studentAnswerRepository.findByStudentIdAndQuestionId(studentId, q.getId()).isPresent())
                .collect(Collectors.toList());
        
        dto.setCompletedQuestions(answeredQuestions.size());
        dto.setTotalQuestions(allQuestions.size());
        
        return dto;
    }
    
    /**
     * 转换为带答案的QuestionDTO
     */
    private QuestionDTO convertToQuestionDTOWithAnswer(Question question, Integer studentId) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setModuleId(question.getQuestionModule().getId());
        dto.setTitle(question.getTitle());
        dto.setSubtitle(question.getSubtitle());
        dto.setQuestionContent(question.getQuestionContent());
        dto.setQuestionOrder(question.getQuestionOrder());
        dto.setIsRequired(question.getIsRequired());
        dto.setCreatedAt(question.getCreatedAt());
        
        // 获取学生答案
        Optional<StudentAnswer> answerOpt = studentAnswerRepository.findByStudentIdAndQuestionId(studentId, question.getId());
        if (answerOpt.isPresent()) {
            StudentAnswer answer = answerOpt.get();
            dto.setAnswerContent(answer.getAnswerContent());
            dto.setAnswerTime(answer.getAnswerTime());
            dto.setIsAnswered(true);
        } else {
            dto.setIsAnswered(false);
        }
        
        return dto;
    }
    
    /**
     * 转换为StudentLevelProgressDTO
     */
    private StudentLevelProgressDTO convertToStudentLevelProgressDTO(StudentLevelProgress progress) {
        StudentLevelProgressDTO dto = new StudentLevelProgressDTO();
        dto.setId(progress.getId());
        dto.setStudentId(progress.getStudent().getId());
        dto.setStudentName(progress.getStudent().getRealName());
        dto.setModuleId(progress.getQuestionModule().getId());
        dto.setModuleName(progress.getQuestionModule().getModuleName());
        dto.setLevelNumber(progress.getLevelNumber());
        dto.setIsCompleted(progress.getIsCompleted());
        dto.setIsUnlocked(progress.getIsUnlocked());
        dto.setCompletedAt(progress.getCompletedAt());
        dto.setUnlockedAt(progress.getUnlockedAt());
        dto.setCreatedAt(progress.getCreatedAt());
        return dto;
    }
}
