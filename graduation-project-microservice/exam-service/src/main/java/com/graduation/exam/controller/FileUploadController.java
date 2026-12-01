// 文件上传控制器：处理图片、文档等文件的上传、批量上传和删除
package com.graduation.exam.controller;

import com.graduation.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传管理接口
 */
@RestController
@RequestMapping("/exam/file")
public class FileUploadController {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    /**
     * 上传文件（通用）
     */
    @PostMapping("/upload")
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "文件不能为空");
        }

        try {
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 保存文件
            Path filePath = Paths.get(uploadPath, fileName);
            Files.write(filePath, file.getBytes());

            // 返回文件信息
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("fileName", fileName);
            fileInfo.put("originalName", originalFilename);
            fileInfo.put("filePath", filePath.toString());
            fileInfo.put("fileSize", file.getSize());
            fileInfo.put("contentType", file.getContentType());

            return Result.success(fileInfo);
        } catch (IOException e) {
            return Result.error(500, "文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传图片
     */
    @PostMapping("/upload/image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "图片不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error(400, "只支持图片格式");
        }

        return uploadFile(file);
    }

    /**
     * 上传文档
     */
    @PostMapping("/upload/document")
    public Result<Map<String, Object>> uploadDocument(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "文档不能为空");
        }

        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null) {
            String extension = originalFilename.toLowerCase();
            if (!extension.endsWith(".pdf") && !extension.endsWith(".doc") &&
                !extension.endsWith(".docx") && !extension.endsWith(".xls") &&
                !extension.endsWith(".xlsx") && !extension.endsWith(".ppt") &&
                !extension.endsWith(".pptx") && !extension.endsWith(".txt")) {
                return Result.error(400, "只支持文档格式（PDF、Word、Excel、PPT、TXT）");
            }
        }

        return uploadFile(file);
    }

    /**
     * 批量上传文件
     */
    @PostMapping("/upload/batch")
    public Result<Map<String, Object>> uploadBatch(@RequestParam("files") MultipartFile[] files) {
        if (files == null || files.length == 0) {
            return Result.error(400, "文件不能为空");
        }

        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (MultipartFile file : files) {
            try {
                // 复用单个文件上传逻辑
                Result<Map<String, Object>> uploadResult = uploadFile(file);
                if (uploadResult.getCode() == 200) {
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                failCount++;
            }
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("totalCount", files.length);

        return Result.success(result);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/delete/{fileName}")
    public Result<String> deleteFile(@PathVariable String fileName) {
        try {
            Path filePath = Paths.get(uploadPath, fileName);
            Files.deleteIfExists(filePath);
            return Result.success("删除成功");
        } catch (IOException e) {
            return Result.error(500, "删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取上传配置信息
     */
    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("uploadPath", uploadPath);
        config.put("maxFileSize", "10MB"); // 可根据实际配置调整
        return Result.success(config);
    }
}
