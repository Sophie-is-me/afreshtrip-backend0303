package org.zou.uploadFile.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file1")
public class FileController {

    // 最终保存目录，生产环境建议配置到 application.yml
    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return "请选择文件";
        }
        // 原始文件名
        String original = file.getOriginalFilename();
        // 简单处理文件名冲突（也可使用 UUID）
        String fileName = System.currentTimeMillis() + "_" + original;
        // 目标路径
        Path target = Paths.get(uploadPath, fileName);
        // 目录不存在则自动创建
        Files.createDirectories(target.getParent());
        // 落盘
        file.transferTo(target);
        return "上传成功：" + fileName;
    }
}
