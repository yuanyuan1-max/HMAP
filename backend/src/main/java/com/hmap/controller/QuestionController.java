package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.QuestionDTO;
import com.hmap.dto.QuestionModuleDTO;
import com.hmap.dto.StudentLevelProgressDTO;
import com.hmap.service.QuestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/questions")
@CrossOrigin(origins = "*")
public class QuestionController {
    
    private static final Logger logger = LoggerFactory.getLogger(QuestionController.class);
    
    @Autowired
    private QuestionService questionService;
    
    /**
     * 获取所有题目模块
     */
    @GetMapping("/modules")
    public ApiResponse<List<QuestionModuleDTO>> getAllQuestionModules() {
        try {
            List<QuestionModuleDTO> modules = questionService.getAllQuestionModules();
            return ApiResponse.success("获取题目模块成功", modules);
        } catch (Exception e) {
            logger.error("获取题目模块失败", e);
            return ApiResponse.error("获取题目模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学生的题目模块进度
     */
    @GetMapping("/modules/student/{studentId}")
    public ApiResponse<List<QuestionModuleDTO>> getStudentQuestionModules(@PathVariable Integer studentId) {
        try {
            List<QuestionModuleDTO> modules = questionService.getStudentQuestionModules(studentId);
            return ApiResponse.success("获取学生题目模块成功", modules);
        } catch (Exception e) {
            logger.error("获取学生题目模块失败", e);
            return ApiResponse.error("获取学生题目模块失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取指定模块的题目
     */
    @GetMapping("/module/{moduleId}/student/{studentId}")
    public ApiResponse<List<QuestionDTO>> getQuestionsByModuleId(
            @PathVariable Integer moduleId, 
            @PathVariable Integer studentId) {
        try {
            List<QuestionDTO> questions = questionService.getQuestionsByModuleId(moduleId, studentId);
            return ApiResponse.success("获取题目成功", questions);
        } catch (Exception e) {
            logger.error("获取题目失败", e);
            return ApiResponse.error("获取题目失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取指定关卡的题目
     */
    @GetMapping("/module/{moduleId}/level/{levelNumber}/student/{studentId}")
    public ApiResponse<List<QuestionDTO>> getQuestionsByLevel(
            @PathVariable Integer moduleId,
            @PathVariable Integer levelNumber,
            @PathVariable Integer studentId) {
        try {
            List<QuestionDTO> questions = questionService.getQuestionsByLevel(moduleId, levelNumber, studentId);
            return ApiResponse.success("获取关卡题目成功", questions);
        } catch (Exception e) {
            logger.error("获取关卡题目失败", e);
            return ApiResponse.error("获取关卡题目失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学生的关卡进度
     */
    @GetMapping("/module/{moduleId}/levels/student/{studentId}")
    public ApiResponse<List<StudentLevelProgressDTO>> getStudentLevelProgress(
            @PathVariable Integer moduleId,
            @PathVariable Integer studentId) {
        try {
            List<StudentLevelProgressDTO> progress = questionService.getStudentLevelProgress(studentId, moduleId);
            return ApiResponse.success("获取关卡进度成功", progress);
        } catch (Exception e) {
            logger.error("获取关卡进度失败", e);
            return ApiResponse.error("获取关卡进度失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查关卡是否解锁
     */
    @GetMapping("/module/{moduleId}/level/{levelNumber}/unlocked/student/{studentId}")
    public ApiResponse<Map<String, Object>> isLevelUnlocked(
            @PathVariable Integer moduleId,
            @PathVariable Integer levelNumber,
            @PathVariable Integer studentId) {
        try {
            boolean unlocked = questionService.isLevelUnlocked(studentId, moduleId, levelNumber);
            Map<String, Object> result = new HashMap<>();
            result.put("unlocked", unlocked);
            return ApiResponse.success("检查关卡解锁状态成功", result);
        } catch (Exception e) {
            logger.error("检查关卡解锁状态失败", e);
            return ApiResponse.error("检查关卡解锁状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 提交答案
     */
    @PostMapping("/answer")
    public ApiResponse<String> submitAnswer(@RequestBody Map<String, Object> answerData) {
        try {
            Integer studentId = (Integer) answerData.get("studentId");
            Integer questionId = (Integer) answerData.get("questionId");
            String answerContent = (String) answerData.get("answerContent");
            
            if (studentId == null || questionId == null || answerContent == null) {
                return ApiResponse.error("参数不完整");
            }
            
            questionService.submitAnswer(studentId, questionId, answerContent);
            return ApiResponse.success("答案提交成功");
        } catch (Exception e) {
            logger.error("提交答案失败", e);
            return ApiResponse.error("提交答案失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查学生是否可以创建项目
     */
    @GetMapping("/can-create-project/{studentId}")
    public ApiResponse<Map<String, Object>> canCreateProject(@PathVariable Integer studentId) {
        try {
            boolean canCreate = questionService.canCreateProject(studentId);
            int progressPercentage = questionService.getStudentProgressPercentage(studentId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("canCreate", canCreate);
            result.put("progressPercentage", progressPercentage);
            
            return ApiResponse.success("检查完成", result);
        } catch (Exception e) {
            logger.error("检查项目创建权限失败", e);
            return ApiResponse.error("检查项目创建权限失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学生完成进度
     */
    @GetMapping("/progress/{studentId}")
    public ApiResponse<Map<String, Object>> getStudentProgress(@PathVariable Integer studentId) {
        try {
            int progressPercentage = questionService.getStudentProgressPercentage(studentId);
            List<QuestionModuleDTO> modules = questionService.getStudentQuestionModules(studentId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("progressPercentage", progressPercentage);
            result.put("modules", modules);
            
            return ApiResponse.success("获取进度成功", result);
        } catch (Exception e) {
            logger.error("获取学生进度失败", e);
            return ApiResponse.error("获取学生进度失败: " + e.getMessage());
        }
    }
}
