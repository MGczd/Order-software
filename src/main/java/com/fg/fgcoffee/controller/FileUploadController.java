package com.fg.fgcoffee.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    @Value("${upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        if (file.isEmpty()) {
            response.put("code", 400);
            response.put("message", "文件为空");
            return response;
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            response.put("code", 400);
            response.put("message", "只允许上传图片文件");
            return response;
        }
        try {
            File dir = new File(uploadPath).getAbsoluteFile();
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                log.info("Created upload directory: {} (success={})", dir.getAbsolutePath(), created);
            }
            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + suffix;
            File dest = new File(dir, filename);
            file.transferTo(dest);
            log.info("File saved to: {}", dest.getAbsolutePath());

            String imageUrl = "/uploads/images/" + filename;
            response.put("code", 200);
            response.put("data", imageUrl);
            response.put("message", "上传成功");
        } catch (IOException e) {
            log.error("File upload failed", e);
            response.put("code", 500);
            response.put("message", "上传失败: " + e.getMessage());
        }
        return response;
    }
}
