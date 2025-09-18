package com.hmap.service;

import com.hmap.entity.Comment;
import com.hmap.entity.Teacher;
import com.hmap.entity.Project;
import com.hmap.entity.Module;
import com.hmap.repository.CommentRepository;
import com.hmap.repository.TeacherRepository;
import com.hmap.repository.ProjectRepository;
import com.hmap.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 评论服务类
 */
@Service
@Transactional
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    /**
     * 创建评论
     */
    public Comment createComment(Comment comment) {
        // 检查教师是否存在
        if (!teacherRepository.existsById(comment.getTeacherId())) {
            throw new RuntimeException("教师不存在");
        }
        
        // 检查项目或模块是否存在
        if (comment.getProjectId() != null && !projectRepository.existsById(comment.getProjectId())) {
            throw new RuntimeException("项目不存在");
        }
        
        if (comment.getModuleId() != null && !moduleRepository.existsById(comment.getModuleId())) {
            throw new RuntimeException("模块不存在");
        }
        
        // 评论必须针对项目或模块之一，不能同时为空
        if (comment.getProjectId() == null && comment.getModuleId() == null) {
            throw new RuntimeException("评论必须针对项目或模块");
        }
        
        // 评论不能同时针对项目和模块
        if (comment.getProjectId() != null && comment.getModuleId() != null) {
            throw new RuntimeException("评论不能同时针对项目和模块");
        }
        
        return commentRepository.save(comment);
    }
    
    /**
     * 根据ID获取评论
     */
    public Optional<Comment> getCommentById(Integer id) {
        return commentRepository.findById(id);
    }
    
    /**
     * 获取所有评论
     */
    public List<Comment> getAllComments() {
        return commentRepository.findAll();
    }
    
    /**
     * 更新评论
     */
    public Comment updateComment(Comment comment) {
        if (!commentRepository.existsById(comment.getId())) {
            throw new RuntimeException("评论不存在");
        }
        
        return commentRepository.save(comment);
    }
    
    /**
     * 删除评论
     */
    public void deleteComment(Integer id) {
        if (!commentRepository.existsById(id)) {
            throw new RuntimeException("评论不存在");
        }
        commentRepository.deleteById(id);
    }
    
    /**
     * 根据教师ID获取评论列表
     */
    public List<Comment> getCommentsByTeacherId(Integer teacherId) {
        return commentRepository.findByTeacherId(teacherId);
    }
    
    /**
     * 根据项目ID获取评论列表
     */
    public List<Comment> getCommentsByProjectId(Integer projectId) {
        return commentRepository.findByProjectId(projectId);
    }
    
    /**
     * 根据模块ID获取评论列表
     */
    public List<Comment> getCommentsByModuleId(Integer moduleId) {
        return commentRepository.findByModuleId(moduleId);
    }
    
    /**
     * 根据教师ID和项目ID获取评论列表
     */
    public List<Comment> getCommentsByTeacherAndProject(Integer teacherId, Integer projectId) {
        return commentRepository.findByTeacherIdAndProjectId(teacherId, projectId);
    }
    
    /**
     * 根据教师ID和模块ID获取评论列表
     */
    public List<Comment> getCommentsByTeacherAndModule(Integer teacherId, Integer moduleId) {
        return commentRepository.findByTeacherIdAndModuleId(teacherId, moduleId);
    }
    
    /**
     * 根据学生ID获取评论列表（通过团队关系）
     */
    public List<Comment> getCommentsByStudentId(Integer studentId) {
        return commentRepository.findByStudentId(studentId);
    }
    
    /**
     * 检查教师是否有权限评论项目
     */
    public boolean hasTeacherPermissionToCommentProject(Integer teacherId, Integer projectId) {
        // 这里需要检查教师是否指导该项目所属的团队
        // 可以通过ProjectService来检查权限
        return true; // 简化实现，实际应该检查团队关系
    }
    
    /**
     * 检查教师是否有权限评论模块
     */
    public boolean hasTeacherPermissionToCommentModule(Integer teacherId, Integer moduleId) {
        // 这里需要检查教师是否指导该模块所属项目的团队
        // 可以通过ModuleService来检查权限
        return true; // 简化实现，实际应该检查团队关系
    }
}
