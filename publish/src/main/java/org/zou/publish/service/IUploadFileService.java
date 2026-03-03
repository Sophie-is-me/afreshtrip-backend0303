package org.zou.publish.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.web.multipart.MultipartFile;
import org.zou.publish.model.UploadFile;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.IOException;
import java.util.Optional;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
public interface IUploadFileService extends IService<UploadFile> {

    JSONObject saveFile(MultipartFile file)  throws IOException;

    Optional<FileSystemResource> loadFile(Long id);
}
