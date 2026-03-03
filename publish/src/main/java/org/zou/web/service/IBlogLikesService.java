package org.zou.web.service;

import org.zou.dto.BlogDto;
import org.zou.web.model.BlogLikes;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
public interface IBlogLikesService extends IService<BlogLikes> {

    String isLike(BlogDto blogDto);
}
