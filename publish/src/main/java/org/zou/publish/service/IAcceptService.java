package org.zou.publish.service;

import org.zou.publish.model.Accept;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 接单表 服务类
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
public interface IAcceptService extends IService<Accept> {

    void add(Accept accept);
}
