package com.hmap.service;

import com.hmap.entity.QuestionModule;
import com.hmap.repository.QuestionModuleRepository;
import com.hmap.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;

@Service
@Transactional
public class QuestionDataInitService {
    
    @Autowired
    private QuestionModuleRepository questionModuleRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    /**
     * 应用启动时检查题目数据
     * 题目数据现在通过SQL脚本初始化，不再通过代码动态生成
     */
    @PostConstruct
    public void checkQuestionData() {
        try {
            long moduleCount = questionModuleRepository.count();
            long questionCount = questionRepository.count();
            
            if (moduleCount > 0 && questionCount > 0) {
                System.out.println("题目数据已通过SQL脚本初始化完成，模块数量: " + moduleCount + ", 题目数量: " + questionCount);
            } else {
                System.out.println("警告: 题目数据未找到，请确保已执行SQL初始化脚本");
            }
        } catch (Exception e) {
            System.err.println("检查题目数据时发生错误: " + e.getMessage());
        }
    }
    
    /**
     * 检查题目数据是否存在
     * @return true如果数据存在，false如果数据不存在
     */
    public boolean isQuestionDataInitialized() {
        try {
            return questionModuleRepository.count() > 0 && questionRepository.count() > 0;
        } catch (Exception e) {
            System.err.println("检查题目数据状态时发生错误: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取题目数据统计信息
     * @return 包含模块数量和题目数量的字符串
     */
    public String getQuestionDataStats() {
        try {
            long moduleCount = questionModuleRepository.count();
            long questionCount = questionRepository.count();
            return String.format("模块数量: %d, 题目数量: %d", moduleCount, questionCount);
        } catch (Exception e) {
            return "获取统计信息失败: " + e.getMessage();
        }
    }
}
