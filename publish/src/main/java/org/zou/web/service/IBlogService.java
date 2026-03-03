package org.zou.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.BlogDto;
import org.zou.dto.LikeBlogDto;
import org.zou.publish.vo.BlogCommentVo;
import org.zou.publish.vo.BlogVo;
import org.zou.publish.vo.PublishListVo;
import org.zou.web.model.Blog;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
public interface IBlogService extends IService<Blog> {

    void saveBlog(@Valid BlogDto blogDto, Long userId);

    IPage<BlogVo>  getBlog(Long userId, Integer current, Integer size);

    @Transactional
    Boolean updateBlog(Long blogId, BlogDto blogDto, Long userId);

    BlogCommentVo getBlogById(Long id);

    Boolean likeBlog(LikeBlogDto likeBlogDto);

    void viewBlog(LikeBlogDto likeBlogDto);

}
