package org.zou.web.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.BlogDto;
import org.zou.dto.LikeBlogDto;
import org.zou.publish.vo.BlogCommentVo;
import org.zou.publish.vo.BlogVo;
import org.zou.web.model.Blog;
import org.zou.web.model.BlogArticles;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
public interface BlogArticlesService extends IService<BlogArticles> {

    void saveBlog(@Valid BlogDto blogDto, Long userId);

    IPage<BlogVo>  getBlog(BlogDto blogDto);

    @Transactional
    Boolean updateBlog(Long blogId, BlogDto blogDto, Long userId);

    BlogCommentVo getBlogById(Long id,Long userId);

    Boolean likeBlog(LikeBlogDto likeBlogDto);

    void viewBlog(LikeBlogDto likeBlogDto);

    @Transactional
    Boolean commentLikeBlog(LikeBlogDto likeBlogDto);
}
