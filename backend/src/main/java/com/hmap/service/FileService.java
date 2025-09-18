package com.hmap.service;

import com.hmap.dto.CreateDocumentRequest;
import com.hmap.entity.ProjectFile;
import com.hmap.entity.Module;
import com.hmap.entity.Project;
import com.hmap.repository.ProjectFileRepository;
import com.hmap.repository.ProjectRepository;
import com.hmap.repository.ModuleRepository;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 文件服务类
 */
@Service
public class FileService {
    
    @Autowired
    private ProjectFileRepository projectFileRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private ModuleRepository moduleRepository;
    
    @Value("${hmap.upload.path}")
    private String uploadPath;
    
    @Value("${hmap.download.path}")
    private String downloadPath;
    
    /**
     * 上传文件
     */
    public ProjectFile uploadFile(MultipartFile file, Integer moduleId, Integer projectId, 
                                Integer uploaderId, String uploaderType, String description) {
        try {
            // 检查项目或模块是否存在
            if (projectId != null && !projectRepository.existsById(projectId)) {
                throw new RuntimeException("项目不存在");
            }
            if (moduleId != null && !moduleRepository.existsById(moduleId)) {
                throw new RuntimeException("模块不存在");
            }
            
            // 创建上传目录
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath();
            System.out.println("上传目录路径: " + uploadDir.toString());
            
            if (!Files.exists(uploadDir)) {
                System.out.println("创建上传目录: " + uploadDir.toString());
                Files.createDirectories(uploadDir);
            }
            
            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String fileName = UUID.randomUUID().toString() + fileExtension;
            String filePath = uploadDir.toString() + File.separator + fileName;
            
            System.out.println("文件保存路径: " + filePath);
            
            // 保存文件
            file.transferTo(new File(filePath));
            
            // 创建文件记录
            ProjectFile projectFile = new ProjectFile();
            projectFile.setFileName(fileName);
            projectFile.setOriginalName(originalFileName);
            projectFile.setFilePath(filePath);
            projectFile.setFileSize(file.getSize());
            projectFile.setFileType(file.getContentType());
            projectFile.setModuleId(moduleId);
            projectFile.setProjectId(projectId);
            projectFile.setUploaderId(uploaderId);
            projectFile.setUploaderType(uploaderType);
            projectFile.setDescription(description);
            projectFile.setCreatedAt(LocalDateTime.now());
            
            return projectFileRepository.save(projectFile);
            
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 下载文件
     */
    public File downloadFile(Integer fileId) {
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (!fileOpt.isPresent()) {
            throw new RuntimeException("文件不存在");
        }
        
        ProjectFile projectFile = fileOpt.get();
        File file = new File(projectFile.getFilePath());
        
        if (!file.exists()) {
            throw new RuntimeException("文件不存在于服务器");
        }
        
        return file;
    }
    
    /**
     * 将Word文件转换为PDF
     */
    public File convertWordToPdf(Integer fileId) {
        System.out.println("FileService: 开始处理文件ID: " + fileId);
        
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (!fileOpt.isPresent()) {
            System.err.println("FileService: 文件不存在，ID: " + fileId);
            throw new RuntimeException("文件不存在");
        }
        
        ProjectFile projectFile = fileOpt.get();
        System.out.println("FileService: 找到文件: " + projectFile.getOriginalName() + ", 类型: " + projectFile.getFileType());
        
        // 检查是否为Word文件
        if (!isWordFile(projectFile.getFileType())) {
            System.err.println("FileService: 文件不是Word格式: " + projectFile.getFileType());
            throw new RuntimeException("文件不是Word格式");
        }
        
        try {
            // 创建下载目录
            Path downloadDir = Paths.get(downloadPath);
            if (!Files.exists(downloadDir)) {
                Files.createDirectories(downloadDir);
            }
            
            // 生成PDF文件名
            String pdfFileName = UUID.randomUUID().toString() + ".pdf";
            String pdfFilePath = downloadPath + File.separator + pdfFileName;
            
            // 读取Word文件
            FileInputStream fis = new FileInputStream(projectFile.getFilePath());
            XWPFDocument document = new XWPFDocument(fis);
            
            // 创建PDF文件
            File pdfFile = new File(pdfFilePath);
            
            // 使用iText创建PDF
            Document pdfDocument = new Document();
            try {
                PdfWriter.getInstance(pdfDocument, new FileOutputStream(pdfFile));
                pdfDocument.open();
            } catch (DocumentException e) {
                throw new RuntimeException("创建PDF文档失败: " + e.getMessage());
            }
            
            // 遍历Word文档段落
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                
                // 处理段落中的图片
                for (XWPFRun run : paragraph.getRuns()) {
                    if (run.getEmbeddedPictures().size() > 0) {
                        try {
                            for (org.apache.poi.xwpf.usermodel.XWPFPicture picture : run.getEmbeddedPictures()) {
                                byte[] imageBytes = picture.getPictureData().getData();
                                Image image = Image.getInstance(imageBytes);
                                image.scaleToFit(400, 300); // 设置图片大小
                                image.setAlignment(Image.ALIGN_CENTER);
                                pdfDocument.add(image);
                                pdfDocument.add(new Paragraph(" ")); // 添加空行
                            }
                        } catch (Exception e) {
                            System.err.println("添加图片到PDF失败: " + e.getMessage());
                        }
                    }
                }
                
                if (text != null && !text.trim().isEmpty()) {
                    try {
                        // 检查段落样式
                        String style = paragraph.getStyle();
                        if (style != null) {
                            if (style.contains("Heading1") || style.contains("Title")) {
                                // 一级标题
                                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
                                pdfDocument.add(new Paragraph(text, titleFont));
                            } else if (style.contains("Heading2")) {
                                // 二级标题
                                Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
                                pdfDocument.add(new Paragraph(text, headingFont));
                            } else if (style.contains("Heading3")) {
                                // 三级标题
                                Font subHeadingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
                                pdfDocument.add(new Paragraph(text, subHeadingFont));
                            } else if (style.contains("List")) {
                                // 列表项
                                pdfDocument.add(new Paragraph("• " + text));
                            } else {
                                // 普通段落
                                pdfDocument.add(new Paragraph(text));
                            }
                        } else {
                            // 检查是否为列表项（通过缩进判断）
                            if (paragraph.getIndentationLeft() > 0) {
                                pdfDocument.add(new Paragraph("  • " + text));
                            } else {
                                pdfDocument.add(new Paragraph(text));
                            }
                        }
                        
                        // 添加段落间距
                        pdfDocument.add(new Paragraph(" "));
                    } catch (DocumentException e) {
                        // 忽略单个段落的错误，继续处理其他内容
                        System.err.println("添加段落到PDF失败: " + e.getMessage());
                    }
                }
            }
            
            // 遍历Word文档表格
            for (XWPFTable table : document.getTables()) {
                try {
                    // 创建PDF表格
                    PdfPTable pdfTable = new PdfPTable(table.getRows().get(0).getTableCells().size());
                    pdfTable.setWidthPercentage(100);
                    
                    for (XWPFTableRow row : table.getRows()) {
                        for (XWPFTableCell cell : row.getTableCells()) {
                            String cellText = cell.getText();
                            if (cellText == null) cellText = "";
                            
                            PdfPCell pdfCell = new PdfPCell(new Paragraph(cellText));
                            pdfCell.setPadding(5);
                            pdfTable.addCell(pdfCell);
                        }
                    }
                    
                    pdfDocument.add(pdfTable);
                    pdfDocument.add(new Paragraph(" ")); // 添加空行
                } catch (Exception e) {
                    System.err.println("添加表格到PDF失败: " + e.getMessage());
                    // 如果表格转换失败，尝试将表格内容作为普通文本添加
                    for (XWPFTableRow row : table.getRows()) {
                        StringBuilder rowText = new StringBuilder();
                        for (XWPFTableCell cell : row.getTableCells()) {
                            rowText.append(cell.getText()).append(" | ");
                        }
                        try {
                            pdfDocument.add(new Paragraph(rowText.toString()));
                        } catch (DocumentException ex) {
                            System.err.println("添加表格行到PDF失败: " + ex.getMessage());
                        }
                    }
                }
            }
            
            // 关闭文档
            pdfDocument.close();
            fis.close();
            document.close();
            
            return pdfFile;
            
        } catch (IOException e) {
            throw new RuntimeException("Word转PDF失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取文件列表
     */
    public List<ProjectFile> getFilesByModuleId(Integer moduleId) {
        return projectFileRepository.findByModuleId(moduleId);
    }
    
    /**
     * 获取文件列表
     */
    public List<ProjectFile> getFilesByProjectId(Integer projectId) {
        return projectFileRepository.findByProjectId(projectId);
    }
    
    /**
     * 根据学生ID获取可访问的文件
     */
    public List<ProjectFile> getFilesByStudentId(Integer studentId) {
        return projectFileRepository.findByStudentId(studentId);
    }
    
    /**
     * 根据教师ID获取可访问的文件
     */
    public List<ProjectFile> getFilesByTeacherId(Integer teacherId) {
        return projectFileRepository.findByTeacherId(teacherId);
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(Integer fileId) {
        System.out.println("FileService: 开始删除文件，ID: " + fileId);
        
        Optional<ProjectFile> fileOpt = projectFileRepository.findById(fileId);
        if (!fileOpt.isPresent()) {
            System.err.println("FileService: 文件不存在，ID: " + fileId);
            throw new RuntimeException("文件不存在，ID: " + fileId);
        }
        
        ProjectFile projectFile = fileOpt.get();
        System.out.println("FileService: 找到文件: " + projectFile.getOriginalName() + ", 路径: " + projectFile.getFilePath());
        
        // 删除物理文件
        File file = new File(projectFile.getFilePath());
        if (file.exists()) {
            boolean deleted = file.delete();
            System.out.println("FileService: 物理文件删除" + (deleted ? "成功" : "失败"));
        } else {
            System.out.println("FileService: 物理文件不存在，跳过删除");
        }
        
        // 删除数据库记录
        projectFileRepository.deleteById(fileId);
        System.out.println("FileService: 数据库记录删除成功");
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
    
    /**
     * 创建文档
     */
    public ProjectFile createDocument(CreateDocumentRequest request) {
        try {
            // 检查模块是否存在
            Optional<com.hmap.entity.Module> moduleOpt = moduleRepository.findById(request.getModuleId());
            if (!moduleOpt.isPresent()) {
                throw new RuntimeException("模块不存在");
            }
            
            com.hmap.entity.Module module = moduleOpt.get();
            
            // 获取项目信息以确定团队
            Optional<Project> projectOpt = projectRepository.findById(module.getProjectId());
            if (!projectOpt.isPresent()) {
                throw new RuntimeException("项目不存在");
            }
            
            Project project = projectOpt.get();
            
            // 创建文档目录结构：downloads/team_{teamId}/user_{userId}_{userType}/
            String teamDir = "team_" + project.getTeamId();
            String userDir = "user_" + request.getAuthorId() + "_" + request.getAuthorType();
            String documentDir = downloadPath + File.separator + teamDir + File.separator + userDir;
            
            // 确保目录存在
            Path dirPath = Paths.get(documentDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            
            // 生成Word文档文件名和路径
            String fileName = "document_" + System.currentTimeMillis() + ".doc";
            String filePath = documentDir + File.separator + fileName;
            
            // 创建Word兼容的HTML格式文档
            String wordContent = createWordDocument(request.getTitle(), request.getContent());
            
            // 将Word文档内容写入文件
            try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write(wordContent);
            }
            
            // 创建文档记录
            ProjectFile document = new ProjectFile();
            document.setFileName(fileName);
            document.setOriginalName(request.getTitle() + ".doc");
            document.setFilePath(filePath);
            document.setFileSize((long) wordContent.getBytes(StandardCharsets.UTF_8).length);
            document.setFileType("application/msword");
            document.setModuleId(request.getModuleId());
            document.setProjectId(module.getProjectId());
            document.setUploaderId(request.getAuthorId());
            document.setUploaderType(request.getAuthorType());
            document.setDescription("文档内容：" + request.getContent().substring(0, Math.min(100, request.getContent().length())));
            document.setCreatedAt(LocalDateTime.now());
            
            return projectFileRepository.save(document);
            
        } catch (Exception e) {
            throw new RuntimeException("创建文档失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查是否为Word文件
     */
    private boolean isWordFile(String contentType) {
        return contentType != null && (
            contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
            contentType.equals("application/msword")
        );
    }
    
    /**
     * 创建Word兼容的HTML文档
     */
    private String createWordDocument(String title, String content) {
        // 调试日志
        System.out.println("创建Word文档 - 标题: " + title);
        System.out.println("创建Word文档 - 内容长度: " + (content != null ? content.length() : 0));
        if (content != null && content.contains("<img")) {
            System.out.println("检测到图片标签，内容包含: " + content.substring(0, Math.min(200, content.length())));
            // 统计图片数量
            int imgCount = content.split("<img").length - 1;
            System.out.println("图片数量: " + imgCount);
        }
        
        // 创建Word兼容的HTML格式，保留HTML标签和图片
        StringBuilder wordHtml = new StringBuilder();
        wordHtml.append("<!DOCTYPE html>\n");
        wordHtml.append("<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" \n");
        wordHtml.append("      xmlns:w=\"urn:schemas-microsoft-com:office:word\" \n");
        wordHtml.append("      xmlns=\"http://www.w3.org/TR/REC-html40\">\n");
        wordHtml.append("<head>\n");
        wordHtml.append("  <meta charset=\"UTF-8\">\n");
        wordHtml.append("  <title>").append(escapeHtml(title)).append("</title>\n");
        wordHtml.append("  <style>\n");
        wordHtml.append("    body { font-family: \"Microsoft YaHei\", Arial, sans-serif; line-height: 1.6; margin: 20px; }\n");
        wordHtml.append("    h1 { font-size: 24px; font-weight: bold; margin-bottom: 20px; }\n");
        wordHtml.append("    p { margin: 10px 0; }\n");
        wordHtml.append("    img { max-width: 100%; height: auto; }\n");
        wordHtml.append("  </style>\n");
        wordHtml.append("  <!--[if gte mso 9]>\n");
        wordHtml.append("  <xml>\n");
        wordHtml.append("    <w:WordDocument>\n");
        wordHtml.append("      <w:View>Print</w:View>\n");
        wordHtml.append("      <w:Zoom>90</w:Zoom>\n");
        wordHtml.append("    </w:WordDocument>\n");
        wordHtml.append("  </xml>\n");
        wordHtml.append("  <![endif]-->\n");
        wordHtml.append("</head>\n");
        wordHtml.append("<body>\n");
        wordHtml.append("  <h1>").append(escapeHtml(title)).append("</h1>\n");
        // 直接使用content，因为它是编辑器内容，不是完整HTML文档
        wordHtml.append("  <div>").append(content).append("</div>\n");
        wordHtml.append("</body>\n");
        wordHtml.append("</html>");
        
        return wordHtml.toString();
    }
    
    /**
     * 提取HTML文档中的body内容
     */
    private String extractBodyContent(String htmlContent) {
        System.out.println("extractBodyContent 输入内容长度: " + (htmlContent != null ? htmlContent.length() : 0));
        System.out.println("extractBodyContent 内容预览: " + (htmlContent != null ? htmlContent.substring(0, Math.min(200, htmlContent.length())) : "null"));
        
        if (htmlContent == null || !htmlContent.contains("<body>")) {
            System.out.println("没有找到<body>标签，直接返回原内容");
            return htmlContent; // 如果没有body标签，直接返回原内容
        }
        
        // 查找body标签之间的内容
        int bodyStart = htmlContent.indexOf("<body>");
        int bodyEnd = htmlContent.lastIndexOf("</body>");
        
        System.out.println("bodyStart: " + bodyStart + ", bodyEnd: " + bodyEnd);
        
        if (bodyStart != -1 && bodyEnd != -1 && bodyEnd > bodyStart) {
            String bodyContent = htmlContent.substring(bodyStart + 6, bodyEnd).trim();
            System.out.println("提取的body内容长度: " + bodyContent.length());
            System.out.println("提取的body内容预览: " + bodyContent.substring(0, Math.min(200, bodyContent.length())));
            return bodyContent;
        }
        
        System.out.println("解析失败，返回原内容");
        return htmlContent; // 如果解析失败，返回原内容
    }
    
    /**
     * HTML转义
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
    
    /**
     * 更新文件内容
     */
    public ProjectFile updateFile(Integer fileId, CreateDocumentRequest request) {
        try {
            // 查找现有文件
            ProjectFile existingFile = projectFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("文件不存在"));
            
            // 直接保存HTML内容到content字段，不重新生成Word文档
            existingFile.setContent(request.getContent());
            existingFile.setFileType("application/msword");
            
            // 保存更新
            return projectFileRepository.save(existingFile);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("文件更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取文件内容
     */
    public String getFileContent(Integer fileId) {
        try {
            ProjectFile file = projectFileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("文件不存在"));
            
            if (file.getContent() != null) {
                // 如果content字段有内容，直接返回
                return file.getContent();
            } else {
                // 如果content字段为空，尝试从文件读取
                File fileObj = new File(file.getFilePath());
                if (fileObj.exists()) {
                    return new String(java.nio.file.Files.readAllBytes(fileObj.toPath()), StandardCharsets.UTF_8);
                } else {
                    return "";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取文件内容失败：" + e.getMessage());
        }
    }
}
