package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.CommentDTO;
import com.hmap.entity.Comment;
import com.hmap.service.CommentService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/comments")
@CrossOrigin(origins = "*")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    /**
     * 创建评论
     */
    @PostMapping
    public ApiResponse<CommentDTO> createComment(@Valid @RequestBody Comment comment) {
        try {
            Comment createdComment = commentService.createComment(comment);
            CommentDTO commentDTO = EntityToDTOConverter.convertToCommentDTO(createdComment);
            return ApiResponse.success("评论创建成功", commentDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据ID获取评论
     */
    @GetMapping("/{id}")
    public ApiResponse<CommentDTO> getCommentById(@PathVariable Integer id) {
        try {
            Optional<Comment> comment = commentService.getCommentById(id);
            if (comment.isPresent()) {
                CommentDTO commentDTO = EntityToDTOConverter.convertToCommentDTO(comment.get());
                return ApiResponse.success("获取评论信息成功", commentDTO);
            } else {
                return ApiResponse.error("评论不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取所有评论
     */
    @GetMapping
    public ApiResponse<List<CommentDTO>> getAllComments() {
        try {
            List<Comment> comments = commentService.getAllComments();
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取评论列表成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新评论
     */
    @PutMapping("/{id}")
    public ApiResponse<CommentDTO> updateComment(@PathVariable Integer id, @Valid @RequestBody Comment comment) {
        try {
            comment.setId(id);
            Comment updatedComment = commentService.updateComment(comment);
            CommentDTO commentDTO = EntityToDTOConverter.convertToCommentDTO(updatedComment);
            return ApiResponse.success("评论更新成功", commentDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Integer id) {
        try {
            commentService.deleteComment(id);
            return ApiResponse.success("评论删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID获取评论列表
     */
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<CommentDTO>> getCommentsByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<Comment> comments = commentService.getCommentsByTeacherId(teacherId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据项目ID获取评论列表
     */
    @GetMapping("/project/{projectId}")
    public ApiResponse<List<CommentDTO>> getCommentsByProjectId(@PathVariable Integer projectId) {
        try {
            List<Comment> comments = commentService.getCommentsByProjectId(projectId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取项目评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据模块ID获取评论列表
     */
    @GetMapping("/module/{moduleId}")
    public ApiResponse<List<CommentDTO>> getCommentsByModuleId(@PathVariable Integer moduleId) {
        try {
            List<Comment> comments = commentService.getCommentsByModuleId(moduleId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取模块评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID和项目ID获取评论列表
     */
    @GetMapping("/teacher/{teacherId}/project/{projectId}")
    public ApiResponse<List<CommentDTO>> getCommentsByTeacherAndProject(@PathVariable Integer teacherId,
                                                                    @PathVariable Integer projectId) {
        try {
            List<Comment> comments = commentService.getCommentsByTeacherAndProject(teacherId, projectId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师项目评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID和模块ID获取评论列表
     */
    @GetMapping("/teacher/{teacherId}/module/{moduleId}")
    public ApiResponse<List<CommentDTO>> getCommentsByTeacherAndModule(@PathVariable Integer teacherId,
                                                                  @PathVariable Integer moduleId) {
        try {
            List<Comment> comments = commentService.getCommentsByTeacherAndModule(teacherId, moduleId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师模块评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取评论列表（通过团队关系）
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<CommentDTO>> getCommentsByStudentId(@PathVariable Integer studentId) {
        try {
            List<Comment> comments = commentService.getCommentsByStudentId(studentId);
            List<CommentDTO> commentDTOs = comments.stream()
                .map(EntityToDTOConverter::convertToCommentDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生可查看评论成功", commentDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
