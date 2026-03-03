package org.zou.web.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.zou.dto.BlogDto;
import org.zou.dto.LikeBlogDto;
import org.zou.publish.vo.*;
import org.zou.web.mapper.*;
import org.zou.web.model.*;
import org.zou.web.service.IBlImageService;
import org.zou.web.service.IBlVideoService;
import org.zou.web.service.IBlogService;
import org.zou.web.service.IUsersService;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {


    private final BlogMapper blogMapper;

    private final IBlVideoService iBlVideoService;

    private final IBlImageService iBlImageService;

    private final IUsersService iUsersService;

    private final BlImageMapper blImageMapper;

    private final BlVideoMapper blVideoMapper;

    private final CommentMapper commentMapper;

    private final UsersMapper usersMapper;

    private final BlogLikesMapper blogLikesMapper;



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
        Blog blog = new Blog();
        BeanUtils.copyProperties(blogDto, blog);
        blog.setUserId(userId);
        blog.setContent(blogDto.getContent()); // map to bl_text
        blog.setCategoryId(blogDto.getCategoryId());
//        blog.setLike(0);
//        blog.setPlay(0);
        blog.setIsPublished(true);
        // Serialize tags
//        if (blogDto.getTags() != null && !blogDto.getTags().isEmpty()) {
//            try {
//                blog.setTags(objectMapper.writeValueAsString(blogDto.getTags()));
//            } catch (Exception e) {
//                blog.setTags("[]");
//            }
//        } else {
//            blog.setTags("[]");
//        }
        LocalDateTime now = LocalDateTime.now();
        blog.setCreatedAt(now);
        blog.setUpdatedAt(now);
        blogMapper.insert(blog);

        Long blogId = blog.getBlId();

        // 2. 插入图片
        if (blogDto.getImageUrl() != null && !blogDto.getImageUrl().isEmpty()) {
            List<BlImage> images = blogDto.getImageUrl().stream()
                    .map(url -> {
                        BlImage img = new BlImage();
                        img.setBlogId(blogId);
                        img.setImgUrl(url);
                        img.setCreatedAt(now);
                        return img;
                    }).toList();
            iBlImageService.saveBatch(images);
        }

        // 3. 插入视频
        if (blogDto.getVideoUrl() != null && !blogDto.getVideoUrl().isEmpty()) {
            List<BlVideo> videos = blogDto.getVideoUrl().stream()
                    .map(url -> {
                        BlVideo v = new BlVideo();
                        v.setBlogId(blogId);
                        v.setViUrl(url);
                        v.setCreatedAt(now);
                        return v;
                    }).toList();
            iBlVideoService.saveBatch(videos);
        }
    }

    @Transactional
    @Override
    public IPage<BlogVo> getBlog(Long userId, Integer current, Integer size) {

        // 1. 分页查博客主表
        Page<Blog> blogPage = new Page<>(current, size);
        //IPage<Blog> page = blogMapper.selectPage(blogPage, new LambdaQueryWrapper<Blog>().eq(Blog::getUserId, userId));
        //
//        Page<Blog> page = myBlogPageByUserId(blogPage, userId);
        LambdaQueryWrapper<Blog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Blog::getBlId);
        IPage<Blog> page = page(blogPage,wrapper);
        List<Blog> blogs = page.getRecords();
        if (blogs.isEmpty()) {
            return new Page<>(current, size);
        }

        List<Long> blogIds = blogs.stream()
                .map(Blog::getBlId)
                .collect(Collectors.toList());

        // 2. 一次性查所有图片
        List<BlVideo> videos = iBlVideoService.getViewList(blogIds);


        // 3. 一次性查所有视频
        List<BlImage>  images = iBlImageService.getImageList(blogIds);


        // 4. 按 blogId 分组
        Map<Long, List<BlImage>> imageMap = images.stream()
                .collect(Collectors.groupingBy(BlImage::getBlogId));

        Map<Long, List<BlVideo>> videoMap = videos.stream()
                .collect(Collectors.groupingBy(BlVideo::getBlogId));

        // 5. 封装 VO
        List<BlogVo> voList = blogs.stream().map(blog -> {
            BlogVo vo = new BlogVo();
            BeanUtils.copyProperties(blog, vo);
            vo.setContent(blog.getContent());
            vo.setLike(blog.getLikeCount());
            vo.setCategoryId(blog.getCategoryId());
            vo.setPlay(blog.getPlayCount());
            vo.setCreatedAt(blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
            vo.setUpdatedAt(blog.getUpdatedAt() != null ? blog.getUpdatedAt().toString() : null);
            vo.setCoverUrl(blog.getCoverUrl());
            // Parse tags
//            if (StringUtils.hasText(blog.getTags())) {
//                try {
//                    vo.setTags(objectMapper.readValue(blog.getTags(), new TypeReference<List<String>>() {}));
//                } catch (Exception e) {
//                    vo.setTags(Collections.emptyList());
//                }
//            } else {
//                vo.setTags(Collections.emptyList());
//            }
            // Map images
            List<ImageUrlVo> imageVos = imageMap.getOrDefault(blog.getBlId(), Collections.emptyList()).stream()
                    .map(img -> {
                        ImageUrlVo imgVo = new ImageUrlVo();
                        imgVo.setImgUrl(img.getImgUrl());
                        return imgVo;
                    }).collect(Collectors.toList());
            vo.setImageUrl(imageVos);
            // Map videos
            List<VideoUrlVo> videoVos = videoMap.getOrDefault(blog.getBlId(), Collections.emptyList()).stream()
                    .map(vid -> {
                        VideoUrlVo vidVo = new VideoUrlVo();
                        vidVo.setViUrl(vid.getViUrl());
                        return vidVo;
                    }).collect(Collectors.toList());
            vo.setVideoUrl(videoVos);
            // Set author (same user)
            Users author = iUsersService.getById(userId);
            if (author != null) {
                AuthorVo authorVo = new AuthorVo();
                authorVo.setNickname(author.getNickname());
                authorVo.setAvatar(author.getImageUrl());
                vo.setAuthor(authorVo);
            }
            return vo;
        }).collect(Collectors.toList());
        // 6. 返回分页对象
        Page<BlogVo> voPage = new Page<>(current, size, page.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    private Page<Blog> myBlogPageByUserId(Page<Blog> blogPage,Long userId){
        LambdaQueryWrapper<Blog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blog::getUserId,userId);
        return page(blogPage, wrapper);
    }

    /**
     * 更新博客
     */
    @Transactional
    @Override
    public Boolean updateBlog(Long blogId, BlogDto blogDto, Long userId){
        // 1. 检查博客是否存在且属于用户
        Blog existingBlog = blogMapper.selectOne(new LambdaQueryWrapper<Blog>()
                .eq(Blog::getBlId, blogId)
                .eq(Blog::getUserId, userId));
        Assert.isTrue(existingBlog !=null  ,"博客不存在或无权限编辑");

        // 2. 更新博客
        Blog blog = new Blog();
        BeanUtils.copyProperties(blogDto, blog);
        blog.setBlId(blogId);
        blog.setUserId(userId);
        blog.setContent(blogDto.getContent());
        blog.setCategoryId(blogDto.getCategoryId());
        // Serialize tags
//        if (blogDto.getTags() != null && !blogDto.getTags().isEmpty()) {
//            try {
//                blog.setTags(objectMapper.writeValueAsString(blogDto.getTags()));
//            } catch (Exception e) {
//                blog.setTags("[]");
//            }
//        } else {
//            blog.setTags("[]");
//        }
        LocalDateTime now = LocalDateTime.now();
        blog.setUpdatedAt(now);
        blogMapper.updateById(blog);

        // 3. 删除旧图片
        iBlImageService.remove(new LambdaQueryWrapper<BlImage>().eq(BlImage::getBlogId, blogId));

        // 4. 插入新图片
        if (blogDto.getImageUrl() != null && !blogDto.getImageUrl().isEmpty()) {
            List<BlImage> images = blogDto.getImageUrl().stream()
                    .map(url -> {
                        BlImage img = new BlImage();
                        img.setBlogId(blogId);
                        img.setImgUrl(url);
                        img.setCreatedAt(now);
                        return img;
                    }).toList();
            iBlImageService.saveBatch(images);
        }

        // 5. 删除旧视频
        iBlVideoService.remove(new LambdaQueryWrapper<BlVideo>().eq(BlVideo::getBlogId, blogId));

        // 6. 插入新视频
        if (blogDto.getVideoUrl() != null && !blogDto.getVideoUrl().isEmpty()) {
            List<BlVideo> videos = blogDto.getVideoUrl().stream()
                    .map(url -> {
                        BlVideo v = new BlVideo();
                        v.setBlogId(blogId);
                        v.setViUrl(url);
                        v.setCreatedAt(now);
                        return v;
                    }).toList();
            iBlVideoService.saveBatch(videos);
        }
        return true;
    }

    /**
     * 通过博客id获取博客详情
     * @param id
     * @return
     */
    @Override
    public BlogCommentVo getBlogById(Long id) {
        Assert.isTrue(id!=null,"参数错误!");
        BlogCommentVo blogCommentVo = new BlogCommentVo();
        Blog blog = blogMapper.selectById(id);
        Assert.isTrue(blog!=null,"博客为空!");
        List<BlImage> images = blImageMapper.selectList(new LambdaQueryWrapper<BlImage>().eq(BlImage::getBlogId, id));
        List<BlVideo> videos = blVideoMapper.selectList(new LambdaQueryWrapper<BlVideo>().eq(BlVideo::getBlogId, id));
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>().eq(Comment::getArticleId, id));

        // Get unique user IDs from comments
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
        blogCommentVo.setContent(blog.getContent());
        blogCommentVo.setLike(blog.getLikeCount());
        blogCommentVo.setPlay(blog.getPlayCount());
        blogCommentVo.setCreatedAt(blog.getCreatedAt() != null ? blog.getCreatedAt().toString() : null);
        blogCommentVo.setUpdatedAt(blog.getUpdatedAt() != null ? blog.getUpdatedAt().toString() : null);
        // Parse tags
//        if (StringUtils.hasText(blog.getTags())) {
//            try {
//                blogCommentVo.setTags(objectMapper.readValue(blog.getTags(), new TypeReference<List<String>>() {}));
//            } catch (Exception e) {
//                blogCommentVo.setTags(Collections.emptyList());
//            }
//        } else {
//            blogCommentVo.setTags(Collections.emptyList());
//        }
        // Map images
        List<ImageUrlVo> imageVos = images.stream()
                .map(img -> {
                    ImageUrlVo imgVo = new ImageUrlVo();
                    imgVo.setImgUrl(img.getImgUrl());
                    return imgVo;
                }).collect(Collectors.toList());
        blogCommentVo.setImageUrl(imageVos);
        // Map videos
        List<VideoUrlVo> videoVos = videos.stream()
                .map(vid -> {
                    VideoUrlVo vidVo = new VideoUrlVo();
                    vidVo.setViUrl(vid.getViUrl());
                    return vidVo;
                }).collect(Collectors.toList());
        blogCommentVo.setVideoUrl(videoVos);

        // Convert comments to CommentVo with author info and build reply tree
        Map<Long, CommentVo> commentVoMap = new HashMap<>();
        List<CommentVo> rootComments = new ArrayList<>();

        for (Comment comment : comments) {
            CommentVo commentVo = new CommentVo();
            BeanUtils.copyProperties(comment, commentVo);
//            commentVo.setCreatedAt(comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null);
            commentVo.setUpdatedAt(comment.getUpdatedAt() != null ? comment.getUpdatedAt().toString() : null);
            commentVo.setLikes(comment.getLikeCount() != null ? comment.getLikeCount() : 0);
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

            if (comment.getReplyToCommentId() == null) {
                rootComments.add(commentVo);
            }
        }

        // Build reply tree
        for (Comment comment : comments) {
            if (comment.getReplyToCommentId() != null) {
                CommentVo parentVo = commentVoMap.get(comment.getReplyToCommentId());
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
        Users author = usersMapper.selectById(blog.getUserId());
        if (author != null) {
            AuthorVo authorVo = new AuthorVo();
            authorVo.setNickname(author.getNickname());
            authorVo.setAvatar(author.getImageUrl());
            blogCommentVo.setAuthor(authorVo);
        }
        return blogCommentVo;
    }

    /**
     * 博客
     * @param likeBlogDto
     * @return
     */
    @Override
    @Transactional
    public Boolean likeBlog(LikeBlogDto likeBlogDto) {
        // 查询博客是否存在
        Long blId = likeBlogDto.getBlId();
        Long userId = likeBlogDto.getUserId();
        Blog blog = baseMapper.selectById(blId);
        String type = likeBlogDto.getType();
        Assert.isTrue(blog!=null,"博客不存在");
        // 点赞+1 或 减一
        String sql = "";
        LocalDateTime now = LocalDateTime.now();
        if("1".equals(type)){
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
                new LambdaUpdateWrapper<Blog>()
                        .eq(Blog::getBlId, blId)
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
        String sql = "play_count = play_count + 1";
        update(
                new LambdaUpdateWrapper<Blog>()
                        .eq(Blog::getBlId, blId)
                        .setSql(sql)
        );

    }
}
