package org.zou.web.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.BlogDto;
import org.zou.dto.LikeBlogDto;
import org.zou.publish.vo.*;
import org.zou.web.constant.BlogStauts;
import org.zou.web.mapper.*;
import org.zou.web.model.*;
import org.zou.web.service.*;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
@Service
@RequiredArgsConstructor
public class BlogArticlesServiceImpl extends ServiceImpl<BlogArticlesMapper, BlogArticles> implements BlogArticlesService {

    private final IBlogLikesService iBlogLikesService;
    @Value("${file.prefix}")
    private String prefix;



    private final IUsersService iUsersService;

    private final CommentMapper commentMapper;

    private final UsersMapper usersMapper;

    private final BlogLikesMapper blogLikesMapper;

    private final BlogArticlesMapper blogArticlesMapper;

    private final MediaService mediaService;
    private final MediaMapper mediaMapper;

    private final CommentLikesMapper commentLikesMapper;


    /**
     * 保存Blog
     * @param blogDto
     * @param userId
     * @return
     */
    @Override
    @Transactional
    public void saveBlog(BlogDto blogDto, Long userId) {
        // 1. 插入博客
        BlogArticles blog = new BlogArticles();
        // 用户ID
        blog.setClientId(userId);
        // 博客内容
        blog.setContent(blogDto.getContent());
        // 博客分类
        blog.setCategoryId(blogDto.getCategoryId());
        // 博客发布状态 默认1 发布
        blog.setStatus("1");
        // 标题
        blog.setTitle(blogDto.getTitle());
        // 点赞数量
        blog.setLikeCount(0);
        // 观看数量
        blog.setViewCount(0);
        // 展示图片
        blog.setShowcaseImage(blogDto.getCoverUrl());
        OffsetDateTime now = OffsetDateTime.now();
        blog.setCreatedAt(now);
        blog.setUpdatedAt(now);
        blogArticlesMapper.insert(blog);
        Long blogId = blog.getId();

        // 更新分享url连接
        String shareToken = prefix+  blogId;
        // 更新
        LambdaUpdateWrapper<BlogArticles> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(BlogArticles::getShareToken,shareToken);
        updateWrapper.eq(BlogArticles::getId,blogId);
        update(updateWrapper);
        // 2. 插入图片
        if (blogDto.getImageUrl() != null && !blogDto.getImageUrl().isEmpty()) {
            List<Media> images = blogDto.getImageUrl().stream()
                    .map(url -> {
                        Media media = new Media();
                        media.setArticleId(blogId);
                        media.setMediaUrl(url);
                        media.setCreatedAt(now);
                        media.setMediaType(BlogStauts.MEDIATYPE_IMG);
                        return media;
                    }).toList();
            mediaService.saveBatch(images);
        }

        // 3. 插入视频

        if (blogDto.getVideoUrl() != null && !blogDto.getVideoUrl().isEmpty()) {
            List<Media> videos = blogDto.getVideoUrl().stream()
                    .map(url -> {
                        Media media = new Media();
                        media.setArticleId(blogId);
                        media.setMediaUrl(url);
                        media.setCreatedAt(now);
                        media.setMediaType(BlogStauts.MEDIATYPE_VIEW);
                        return media;
                    }).toList();
            mediaService.saveBatch(videos);
        }
    }

    @Transactional
    @Override
    public IPage<BlogVo> getBlog(BlogDto blogDto) {
        // 1. 分页查博客主表
        Integer size = blogDto.getSize();
        size = size==null?10:size;
        Integer current = blogDto.getCurrent();
        current = current==null?1:current;
        // 搜索条件 标题
        String title = blogDto.getTitle();
        Integer categoryId = blogDto.getCategoryId();
        categoryId = categoryId==null?0:categoryId;
        Page<BlogArticles> blogPage = new Page<>(current, size);
        LambdaQueryWrapper<BlogArticles> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(BlogArticles::getId);
        // 0=全部不用搜索
        if(categoryId !=0  ){
            wrapper.eq(BlogArticles::getCategoryId,categoryId);
        }
        // 按标题搜索
        if(StringUtils.isNotBlank(blogDto.getTitle())){
            wrapper.like(BlogArticles::getTitle,title);
        }
        IPage<BlogArticles> page = page(blogPage,wrapper);
        List<BlogArticles> blogs = page.getRecords();
        if (blogs.isEmpty()) {
            return new Page<>(current, size);
        }

        List<Long> blogIds = blogs.stream()
                .map(BlogArticles::getId)
                .collect(Collectors.toList());

//        // 2. 一次性查所有图片
//        List<BlVideo> videos = iBlVideoService.getViewList(blogIds);
//
//
//        // 3. 一次性查所有视频
//        List<BlImage>  images = iBlImageService.getImageList(blogIds);

        List<Media> mediaList = mediaService.getImageList(blogIds);

        Map<Long, List<Media>> collect = mediaList.stream().collect(Collectors.groupingBy(Media::getId));


        // 4. 按 blogId 分组
//        Map<Long, List<BlImage>> imageMap = images.stream()
//                .collect(Collectors.groupingBy(BlImage::getBlogId));
//
//        Map<Long, List<BlVideo>> videoMap = videos.stream()
//                .collect(Collectors.groupingBy(BlVideo::getBlogId));

        // 5. 封装 VO
        List<BlogVo> voList = blogs.stream().map(blog -> {
            BlogVo vo = new BlogVo();
            vo.setBlId(blog.getId());
            vo.setUserId(blog.getClientId());
            vo.setTitle(blog.getTitle());
            vo.setCoverUrl(blog.getShowcaseImage());
            vo.setContent(blog.getContent());
            if(blog.getStatus().equals(BlogStauts.ISPUBLISHED_NO)){
                vo.setIsPublished(false);
            }else{
                vo.setIsPublished(true);
            }

            vo.setLike(blog.getLikeCount());
            vo.setCategoryId(blog.getCategoryId());
            vo.setPlay(blog.getViewCount());
            vo.setCreatedAt(blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
            vo.setUpdatedAt(blog.getUpdatedAt() != null ? blog.getUpdatedAt().toString() : null);

            List<ImageUrlVo> imageVos = collect.getOrDefault(blog.getId(), Collections.emptyList()).stream()
                    .map(img -> {
                        ImageUrlVo imgVo = new ImageUrlVo();
                        imgVo.setImgUrl(img.getMediaUrl());
                        return imgVo;
                    }).collect(Collectors.toList());
            vo.setImageUrl(imageVos);

            Users author = iUsersService.getById(blog.getClientId());
            if (author != null) {
                AuthorVo authorVo = new AuthorVo();
                authorVo.setNickname(author.getNickname());
                authorVo.setAvatar(author.getImageUrl());
                vo.setAuthor(authorVo);
            }
            // 判断登录人是否点过赞,如果点过返回yes,否则返回no
            String isLisk = "0";
            blogDto.setBlId(blog.getId());
            if (blogDto.getUserId()!=0) {
                // 已登录人员查询是否点过赞
                isLisk = iBlogLikesService.isLike(blogDto);
            }
            vo.setIsLike(isLisk);
            return vo;
        }).collect(Collectors.toList());
        // 6. 返回分页对象
        Page<BlogVo> voPage = new Page<>(current, size, page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    private Page<BlogArticles> myBlogPageByUserId(Page<BlogArticles> blogPage,Long userId){
        LambdaQueryWrapper<BlogArticles> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogArticles::getClientId,userId);
        return page(blogPage, wrapper);
    }

    /**
     * 更新博客
     */
    @Transactional
    @Override
    public Boolean updateBlog(Long blogId, BlogDto blogDto, Long userId){
        // 1. 检查博客是否存在且属于用户
        BlogArticles existingBlog = blogArticlesMapper.selectOne(new LambdaQueryWrapper<BlogArticles>()
                .eq(BlogArticles::getId, blogId)
                .eq(BlogArticles::getClientId, userId));
        Assert.isTrue(existingBlog !=null  ,"博客不存在或无权限编辑");

        // 2. 更新博客
        BlogArticles blog = new BlogArticles();
        BeanUtils.copyProperties(blogDto, blog);
        blog.setId(blogId);
        blog.setClientId(userId);
        blog.setContent(blogDto.getContent());
        blog.setCategoryId(blogDto.getCategoryId());

        OffsetDateTime now = OffsetDateTime.now();
        blog.setUpdatedAt(now);
        blogArticlesMapper.updateById(blog);

        // 删除媒体文件
        mediaService.remove(new LambdaQueryWrapper<Media>().eq(Media::getArticleId,blogId));

        // 4. 插入新媒体文件
        if (blogDto.getImageUrl() != null && !blogDto.getImageUrl().isEmpty()) {
            List<Media> imagesList = blogDto.getImageUrl().stream().map(
                    url->{
                        Media media = new Media();
                        media.setArticleId(blogId);
                        media.setMediaUrl(url);
                        media.setCreatedAt(now);
                        media.setMediaType(BlogStauts.MEDIATYPE_IMG);
                        return media;
                    }
            ).toList();
            mediaService.saveBatch(imagesList);
       }



        // 6. 插入新视频
        if (blogDto.getVideoUrl() != null && !blogDto.getVideoUrl().isEmpty()) {
            List<Media> videos = blogDto.getVideoUrl().stream()
                    .map(url -> {
                        Media media = new Media();
                        media.setArticleId(blogId);
                        media.setMediaUrl(url);
                        media.setMediaType(BlogStauts.MEDIATYPE_VIEW);
                        media.setCreatedAt(now);
                        return media;
                    }).toList();
            mediaService.saveBatch(videos);
        }
        return true;
    }

    /**
     * 通过博客id获取博客详情
     * @param id
     * @return
     */
    @Override
    public BlogCommentVo getBlogById(Long id,Long userId) {
        Assert.isTrue(id!=null,"参数错误!");
        BlogCommentVo blogCommentVo = new BlogCommentVo();
        BlogArticles blog = blogArticlesMapper.selectById(id);
        Assert.isTrue(blog!=null,"博客为空!");
        List<Media> images = mediaMapper.selectList(new LambdaQueryWrapper<Media>().eq(Media::getArticleId, id).eq(Media::getMediaType,BlogStauts.MEDIATYPE_IMG));
        List<Media> videos = mediaMapper.selectList(new LambdaQueryWrapper<Media>().eq(Media::getArticleId, id).eq(Media::getMediaType,BlogStauts.MEDIATYPE_VIEW));
        // 评论
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>().eq(Comment::getArticleId, id));

        List<Long> commentUserIds = comments.stream()
                .map(Comment::getClientId)
                .distinct()
                .collect(Collectors.toList());

        // Fetch comment authors
        List<Users> commentUsers = commentUserIds.isEmpty() ? Collections.emptyList() :
                usersMapper.selectBatchIds(commentUserIds);
        Map<Long, Users> commentUserMap = commentUsers.stream()
                .collect(Collectors.toMap(Users::getId, u -> u));

        BeanUtils.copyProperties(blog, blogCommentVo);
        blogCommentVo.setBlId(blog.getId());
        blogCommentVo.setCategory(String.valueOf(blog.getCategoryId()));
        blogCommentVo.setUserId(blog.getClientId());
        blogCommentVo.setContent(blog.getContent());
        blogCommentVo.setIsPublished(true);
        blogCommentVo.setLike(blog.getLikeCount());
        blogCommentVo.setPlay(blog.getViewCount());
        blogCommentVo.setCreatedAt(blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
        blogCommentVo.setUpdatedAt(blog.getUpdatedAt() != null ? blog.getUpdatedAt().toString() : null);
//        List<ImageUrlVo> imageVos = images.stream()
//                .map(img -> {
//                    ImageUrlVo imgVo = new ImageUrlVo();
//                    imgVo.setImgUrl(img.getImgUrl());
//                    return imgVo;
//                }).collect(Collectors.toList());
//        blogCommentVo.setImageUrl(imageVos);
        // Map videos
//        List<VideoUrlVo> videoVos = videos.stream()
//                .map(vid -> {
//                    VideoUrlVo vidVo = new VideoUrlVo();
//                    vidVo.setViUrl(vid.getViUrl());
//                    return vidVo;
//                }).collect(Collectors.toList());
//        blogCommentVo.setVideoUrl(videoVos);

        // Convert comments to CommentVo with author info and build reply tree
        Map<Long, CommentVo> commentVoMap = new HashMap<>();
        List<CommentVo> rootComments = new ArrayList<>();

        for (Comment comment : comments) {
            CommentVo commentVo = new CommentVo();
            BeanUtils.copyProperties(comment, commentVo);
            commentVo.setBlogId(comment.getArticleId());
            commentVo.setUserId(comment.getClientId());
            commentVo.setContent(comment.getCommentContent());
            commentVo.setReplyToCommentId(comment.getParentId());
            OffsetDateTime createdAt = comment.getCreatedAt();
            // 1. 获取年（返回 int，如 2026）
            int year = createdAt.getYear();
            // 2. 获取月（两种方式）
            int month = createdAt.getMonthValue(); // 数字月（1-12），如 2
            String monthStr = String.format("%02d", month);
            // 3. 获取日（当月的第几天，1-31）
            int day = createdAt.getDayOfMonth();
            StringBuffer date = new StringBuffer();
            String createAt = date.append(year).append("-").append(monthStr).append("-").append(day).toString();
            commentVo.setCreatedAt(createAt);
//            commentVo.setUpdatedAt(comment.getUpdatedAt() != null ? comment.getUpdatedAt().toString() : null);
            commentVo.setLikes(comment.getLikeCount());
            // Set author
            Users commentAuthor = commentUserMap.get(comment.getClientId());
            if (commentAuthor != null) {
                AuthorVo authorVo = new AuthorVo();
                authorVo.setNickname(commentAuthor.getNickname());
                authorVo.setAvatar(commentAuthor.getImageUrl());
                commentVo.setAuthor(authorVo);
            }
            // For now, set isLiked to false (can be extended with user context)
            commentVo.setIsLiked(false);

            commentVoMap.put(comment.getId(), commentVo);

//            if (comment.getParentId() == 0) {
                rootComments.add(commentVo);
//            }
        }

        // Build reply tree
        for (Comment comment : comments) {
            if (comment.getReplyToCommentId() != null) {
                CommentVo parentVo = commentVoMap.get(comment.getParentId());
                if (parentVo != null) {
                    CommentVo childVo = commentVoMap.get(comment.getId());
                    if (childVo != null) {
                        if (parentVo.getReplies() == null) {
                            parentVo.setReplies(new ArrayList<>());
                        }
                        parentVo.getReplies().add(childVo);
                    }
                }
            }
        }

        blogCommentVo.setComment(rootComments);

        // Set blog author
        Users author = usersMapper.selectById(blog.getClientId());
        if (author != null) {
            AuthorVo authorVo = new AuthorVo();
            authorVo.setNickname(author.getNickname());
            authorVo.setAvatar(author.getImageUrl());
            blogCommentVo.setAuthor(authorVo);
        }

        // 判断登录人是否点过赞,如果点过返回1,否则返回0
        String isLike = "0";
        if(userId!=0){
            BlogDto blogDto = new BlogDto();
            blogDto.setBlId(id);
            blogDto.setUserId(userId);
            isLike = iBlogLikesService.isLike(blogDto);
        }
        blogCommentVo.setIsLike(isLike);
        return blogCommentVo;
    }

    /**
     * 博客点赞
     * @param likeBlogDto
     * @return
     */
    @Override
    @Transactional
    public Boolean likeBlog(LikeBlogDto likeBlogDto) {
        // 查询博客是否存在
        Long blId = likeBlogDto.getBlId();
        Long userId = likeBlogDto.getUserId();
        BlogArticles blog = baseMapper.selectById(blId);
        Assert.isTrue(blog!=null,"博客不存在");
        // 点赞+1 或 减一
        String sql = "";
        String type = likeBlogDto.getType();
        if("1".equals(type)){
            // 判断是否已经被点赞
//            BlogDto blogDto = new BlogDto();
//            blogDto.setBlId(blId);
//            blogDto.setUserId(userId);
//            iBlogLikesService.isLike(blogDto);
            LambdaQueryWrapper<BlogLikes> bloglikeWrapper = new LambdaQueryWrapper<>();
            bloglikeWrapper.eq(BlogLikes::getArticleId,blId);
            bloglikeWrapper.eq(BlogLikes::getClientId,userId);
            BlogLikes like = blogLikesMapper.selectOne(bloglikeWrapper);
            Assert.isTrue(like==null,"该评论已被点赞");
            // 点赞
            sql = "like_count = like_count + 1 ";
            // 插入点赞记录
            BlogLikes blogLikes = new BlogLikes();
            blogLikes.setArticleId(blId);
            blogLikes.setClientId(userId);
            blogLikesMapper.insert(blogLikes);
        } else if ("0".equals(type)) {
            // 取消点赞
            sql = "like_count = like_count - 1";
            // 删除点赞记录
            LambdaQueryWrapper<BlogLikes> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BlogLikes::getArticleId,blId);
            wrapper.eq(BlogLikes::getClientId,userId);
            blogLikesMapper.delete(wrapper);
        }
        // 更新点赞数量
        boolean updated = update(
                new LambdaUpdateWrapper<BlogArticles>()
                        .eq(BlogArticles::getId, blId)
                        .setSql(sql)
        );
        return updated;
    }

    /**
     * 新增阅读量
     * @param likeBlogDto
     */
    @Override
    public void viewBlog(LikeBlogDto likeBlogDto) {
        Long blId = likeBlogDto.getBlId();
        String sql = "view_count = view_count + 1";
        update(
                new LambdaUpdateWrapper<BlogArticles>()
                        .eq(BlogArticles::getId, blId)
                        .setSql(sql)
        );

    }


    /**
     * 评论点赞
     * @param likeBlogDto
     * @return
     */
    @Transactional
    @Override
    public Boolean commentLikeBlog(LikeBlogDto likeBlogDto) {
        // 查询评论是否存在
        Long commentId = likeBlogDto.getCommentId();
        Long userId = likeBlogDto.getUserId();
        Comment comment = commentMapper.selectById(commentId);
        Assert.isTrue(comment != null,"评论不存在");
        // 点赞+1 或 减一
        String sql = "";
        String type = likeBlogDto.getType();

        if("1".equals(type)){
            // 查询是否已经点赞
            LambdaQueryWrapper<CommentLikes> comLikeWrapper = new LambdaQueryWrapper<>();
            comLikeWrapper.eq(CommentLikes::getCommentId,commentId);
            comLikeWrapper.eq(CommentLikes::getClientId,userId);
            CommentLikes oldCommentLikes = commentLikesMapper.selectOne(comLikeWrapper);
            Assert.isTrue(oldCommentLikes==null,"该评论已被点赞");
            // 点赞
            sql = "like_count = like_count + 1 ";
            // 插入点赞记录
            CommentLikes commentLikes = new CommentLikes();
            commentLikes.setCommentId(commentId);
            commentLikes.setClientId(userId);
            commentLikesMapper.insert(commentLikes);
        } else if ("0".equals(type)) {
            // 取消点赞
            sql = "like_count = like_count - 1";
            // 删除点赞记录
            LambdaQueryWrapper<CommentLikes> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommentLikes::getCommentId,commentId);
            wrapper.eq(CommentLikes::getClientId,userId);
            commentLikesMapper.delete(wrapper);
        }

        LambdaUpdateWrapper<Comment> commentLambdaUpdateWrapper= new LambdaUpdateWrapper<>();
        commentLambdaUpdateWrapper.eq(Comment::getId,commentId).setSql(sql);
        int update = commentMapper.update(commentLambdaUpdateWrapper);
        return update==1 ? true : false;
    }
}
