package com.hmap.repository;

import com.hmap.entity.QuestionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuestionModuleRepository extends JpaRepository<QuestionModule, Integer> {
    
    /**
     * 按顺序获取所有模块
     */
    @Query("SELECT qm FROM QuestionModule qm ORDER BY qm.moduleOrder ASC")
    List<QuestionModule> findAllOrderByModuleOrder();
    
    /**
     * 根据模块名称查找
     */
    QuestionModule findByModuleName(String moduleName);
}
