package org.zou.web.service;

import org.zou.web.model.BlVideo;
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
public interface IBlVideoService extends IService<BlVideo> {
    List<BlVideo> getViewList(List<Long> blogIds);

}
