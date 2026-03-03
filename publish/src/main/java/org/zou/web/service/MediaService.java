package org.zou.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.zou.web.model.BlImage;
import org.zou.web.model.Media;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
public interface MediaService extends IService<Media> {

    List<Media> getImageList(List<Long> blogIds);
}
