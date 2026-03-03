package org.zou.web.service;

import org.zou.web.model.BlImage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
public interface IBlImageService extends IService<BlImage> {

    List<BlImage> getImageList(List<Long> blogIds);
}
