package com.hmap.controller;

import com.hmap.dto.ApiResponse;
import com.hmap.dto.ProjectFileDTO;
import com.hmap.dto.CreateDocumentRequest;
import com.hmap.entity.ProjectFile;
import com.hmap.service.FileService;
import com.hmap.util.EntityToDTOConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件控制器
 */
@RestController
@RequestMapping("/files")
@CrossOrigin(origins = "*")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public ApiResponse<ProjectFile> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "moduleId", required = false) Integer moduleId,
            @RequestParam(value = "projectId", required = false) Integer projectId,
            @RequestParam("uploaderId") Integer uploaderId,
            @RequestParam("uploaderType") String uploaderType,
            @RequestParam(value = "description", required = false) String description) {
        
        try {
            ProjectFile projectFile = fileService.uploadFile(file, moduleId, projectId, 
                uploaderId, uploaderType, description);
            return ApiResponse.success("文件上传成功", projectFile);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 下载文件
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Integer fileId) {
        try {
            File file = fileService.downloadFile(fileId);
            Resource resource = new FileSystemResource(file);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + file.getName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 下载Word文件为PDF
     */
    @GetMapping("/download/{fileId}/pdf")
    public ResponseEntity<Resource> downloadAsPdf(@PathVariable Integer fileId) {
        try {
            File pdfFile = fileService.convertWordToPdf(fileId);
            Resource resource = new FileSystemResource(pdfFile);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + pdfFile.getName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 预览Word文件为PDF（用于在线预览）
     */
    @GetMapping("/{fileId}/preview-pdf")
    public ResponseEntity<Resource> previewWordAsPdf(@PathVariable Integer fileId) {
        try {
            System.out.println("开始转换Word文件为PDF，文件ID: " + fileId);
            File pdfFile = fileService.convertWordToPdf(fileId);
            System.out.println("PDF文件生成成功: " + pdfFile.getAbsolutePath() + ", 大小: " + pdfFile.length());
            
            Resource resource = new FileSystemResource(pdfFile);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "inline; filename=\"" + pdfFile.getName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            System.err.println("Word转PDF失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 根据模块ID获取文件列表
     */
    @GetMapping("/module/{moduleId}")
    public ApiResponse<List<ProjectFileDTO>> getFilesByModuleId(@PathVariable Integer moduleId) {
        try {
            List<ProjectFile> files = fileService.getFilesByModuleId(moduleId);
            List<ProjectFileDTO> fileDTOs = files.stream()
                .map(EntityToDTOConverter::convertToProjectFileDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取模块文件成功", fileDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据项目ID获取文件列表
     */
    @GetMapping("/project/{projectId}")
    public ApiResponse<List<ProjectFileDTO>> getFilesByProjectId(@PathVariable Integer projectId) {
        try {
            List<ProjectFile> files = fileService.getFilesByProjectId(projectId);
            List<ProjectFileDTO> fileDTOs = files.stream()
                .map(EntityToDTOConverter::convertToProjectFileDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取项目文件成功", fileDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据学生ID获取可访问的文件
     */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<ProjectFileDTO>> getFilesByStudentId(@PathVariable Integer studentId) {
        try {
            List<ProjectFile> files = fileService.getFilesByStudentId(studentId);
            List<ProjectFileDTO> fileDTOs = files.stream()
                .map(EntityToDTOConverter::convertToProjectFileDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取学生可访问文件成功", fileDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 根据教师ID获取可访问的文件
     */
    @GetMapping("/teacher/{teacherId}")
    public ApiResponse<List<ProjectFileDTO>> getFilesByTeacherId(@PathVariable Integer teacherId) {
        try {
            List<ProjectFile> files = fileService.getFilesByTeacherId(teacherId);
            List<ProjectFileDTO> fileDTOs = files.stream()
                .map(EntityToDTOConverter::convertToProjectFileDTO)
                .collect(Collectors.toList());
            return ApiResponse.success("获取教师可访问文件成功", fileDTOs);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    public ApiResponse<Void> deleteFile(@PathVariable Integer fileId) {
        try {
            fileService.deleteFile(fileId);
            return ApiResponse.success("文件删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 创建文档
     */
    @PostMapping("/document")
    public ApiResponse<ProjectFile> createDocument(@RequestBody CreateDocumentRequest request) {
        try {
            ProjectFile document = fileService.createDocument(request);
            return ApiResponse.success("文档创建成功", document);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 更新文件内容
     */
    @PutMapping("/{fileId}")
    public ApiResponse<ProjectFileDTO> updateFile(@PathVariable Integer fileId, @RequestBody CreateDocumentRequest request) {
        try {
            ProjectFile updatedFile = fileService.updateFile(fileId, request);
            ProjectFileDTO fileDTO = EntityToDTOConverter.convertToProjectFileDTO(updatedFile);
            return ApiResponse.success("文件更新成功", fileDTO);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 获取文件内容
     */
    @GetMapping("/{fileId}/content")
    public ApiResponse<String> getFileContent(@PathVariable Integer fileId) {
        try {
            String content = fileService.getFileContent(fileId);
            return ApiResponse.success("获取文件内容成功", content);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
