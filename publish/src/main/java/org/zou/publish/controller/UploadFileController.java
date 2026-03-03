package org.zou.publish.controller;


import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.UploadFile;
import org.zou.publish.service.IUploadFileService;
import org.zou.util.FilePreviewUtil;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/file")
public class UploadFileController {


    @Autowired
    private IUploadFileService iUploadFileService;

    // 最终保存目录，生产环境建议配置到 application.yml
    @Value("${file.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) throws IOException {
        JSONObject fileJson = iUploadFileService.saveFile(file);
        return AjaxResult.success(fileJson,"上传成功");
    }

    /**
     * 查看/下载
     * 浏览器访问：GET /file/view/{id}
     * 如为图片将直接展示；其他文件会弹出下载
     */
    @GetMapping("/view/{id}")
    public ResponseEntity<FileSystemResource> view(@PathVariable Long id) {
        return iUploadFileService.loadFile(id)
                .map(res -> {
                    UploadFile uf = iUploadFileService.getById(id); // 自己写一个
                    String suffix = uf.getSuffix();
                    String fileName  = uf.getFileName();
                    try {
                        fileName  =  URLEncoder.encode(fileName, StandardCharsets.UTF_8.name())
                                 .replaceAll("\\+", "%20"); // 空格变 %20，更美观
                    } catch (UnsupportedEncodingException e) {
                        throw new RuntimeException(e);
                    }
                    // 如果是可预览类型就 inline；否则 attachment
                    String dispo = FilePreviewUtil.canPreview(suffix)
                            ? "inline; filename=\"" + fileName + "\""
                            : "attachment; filename=\"" + fileName + "\"";
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_DISPOSITION, dispo)
                            .contentType(MediaType.parseMediaType(uf.getMediaType()))
                            .body(res);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
