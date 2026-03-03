package org.zou.publish.service.impl;

import cn.hutool.json.JSONObject;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.zou.publish.model.UploadFile;
import org.zou.publish.mapper.UploadFileMapper;
import org.zou.publish.service.IUploadFileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
@Service
public class UploadFileServiceImpl extends ServiceImpl<UploadFileMapper, UploadFile> implements IUploadFileService {
    @Value("${file.upload.path}")
    private String rootPath;

    /**
     * 保存文件并返回数据库主键
     */
    @Override
    @Transactional
    public JSONObject saveFile(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename();
        String suffix = FilenameUtils.getExtension(original);  // commons-io
        String newName = UUID.randomUUID() + "." + suffix;
        // 按日期分目录，避免单目录文件过多
        String dateDir = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Path dir = Paths.get(rootPath, dateDir);
        Files.createDirectories(dir);
        Path target = dir.resolve(newName);
        file.transferTo(target);

        UploadFile uf = new UploadFile();
        uf.setFileName(original);
        uf.setSuffix(suffix);
        uf.setMediaType(file.getContentType());
        uf.setFileSize(file.getSize());
        uf.setFilePath(dateDir + "/" + newName); // 存相对路径，方便迁移
        uf.setCreateTime(LocalDateTime.now());
        save(uf);
        JSONObject fileJson = new JSONObject();
        fileJson.putOpt("id", uf.getId());
        fileJson.putOpt("name", uf.getFileName());
        fileJson.putOpt("path", uf.getFilePath());
        return fileJson;
    }


    /**
     * 根据 id 读取文件
     */
    @Override
    public Optional<FileSystemResource> loadFile(Long id) {
        Optional<UploadFile> uploadFile = Optional.ofNullable(baseMapper.selectById(id));
        return  uploadFile.map(uf -> new FileSystemResource(Paths.get(rootPath, uf.getFilePath()).toFile()));
    }

}
