package org.zou.web.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import oracle.ucp.proxy.annotation.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.stereotype.Controller;
import org.zou.dto.BlogDto;
import org.zou.dto.LikeBlogDto;
import org.zou.dto.UserDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Address;
import org.zou.publish.model.Publish;
import org.zou.publish.vo.BlogCommentVo;
import org.zou.util.JwtUtil;
import org.zou.util.JwtUtilTwo;
import org.zou.web.model.BlogArticles;
import org.zou.web.model.Category;
import org.zou.web.service.BlogArticlesService;
import org.zou.web.service.CategoryService;
import org.zou.web.service.IBlogService;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
@RestController
@RequestMapping("/blog")
@RequiredArgsConstructor
@Slf4j
public class BlogController {

//    private final IBlogService blogService;

    private final BlogArticlesService blogArticlesService;
    private final JwtUtil jwtUtil;
    private final CategoryService categoryService;



    /**
     * blog新增
     * @param blogDto
     * @param request
     * @return
     */
    @PostMapping("/saveBlog")
    public AjaxResult createBlog(@Valid @RequestBody BlogDto blogDto,  HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        if(blogDto.getBlId()!=null){
            log.info("执行修改博客信息: 操作人ID: {}", user.getId());
            blogArticlesService.updateBlog(blogDto.getBlId(),blogDto, user.getId());
        }else {
            log.info("执行新增博客信息: 操作人ID:{}", user.getId());
            blogArticlesService.saveBlog(blogDto, user.getId());
        }
        return AjaxResult.success("保存成功");
    }



    /**
     * 我的博客列表

     * @param request
     * @return
     */
    @PostMapping("/my")
    public AjaxResult getMyBlogs( @RequestBody  BlogDto blogDto,
                                    HttpServletRequest request) {
        Long userId = jwtUtil.getLoginUserId(request);
        blogDto.setUserId(userId);
        return AjaxResult.success(blogArticlesService.getBlog( blogDto),"返回我的博客列表");
    }

    /**
     * 博客和评论详细信息
     * @param id
     * @return
     */
    @GetMapping("/get/{id}")
    public AjaxResult getBlogById(@PathVariable Long id,HttpServletRequest request) {
        Long userId = jwtUtil.getLoginUserId(request);
        BlogCommentVo blogById = blogArticlesService.getBlogById(id,userId);
        return AjaxResult.success(blogById,"返回博客成功");
    }


    /**
     * 给博客点赞
     * @param likeBlogDto
     * @return
     */
    @PostMapping("/likeBlog")
    public AjaxResult likeBlog(@RequestBody  LikeBlogDto likeBlogDto, HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        likeBlogDto.setUserId(user.getId());
        System.out.println(user.getId());
        return AjaxResult.success(blogArticlesService.likeBlog(likeBlogDto),"操作成功");
    }

    /**
     * 给评论点赞
     * @param likeBlogDto
     * @return
     */
    @PostMapping("/commentLikeBlog")
    public AjaxResult commentLikeBlog(@RequestBody  LikeBlogDto likeBlogDto, HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        likeBlogDto.setUserId(user.getId());
        return AjaxResult.success(blogArticlesService.commentLikeBlog(likeBlogDto),"操作成功");
    }

    /**
     * 浏览量+1
     * @param likeBlogDto
     * @return
     */
    @PostMapping("/viewBlog")
    public AjaxResult viewBlog(@RequestBody  LikeBlogDto likeBlogDto, HttpServletRequest request) {
        UserDto user = jwtUtil.getUser(request);
        likeBlogDto.setUserId(user.getId());
        blogArticlesService.viewBlog(likeBlogDto);
        return AjaxResult.success("阅读量加1");
    }

    /**
     * 博客分类表
     * @param
     * @return
     */
    @PostMapping("/categoryList")
    public AjaxResult categoryList() {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getId);
        List<Category> list = categoryService.list(queryWrapper);
        return AjaxResult.success(list,"博客分类表");
    }


}
