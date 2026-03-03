package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.zou.dto.CommentDto;
import org.zou.publish.vo.AuthorVo;
import org.zou.result.BizException;
import org.zou.util.AssertUtil;
import org.zou.vo.CommentVo;
import org.zou.web.mapper.BlogArticlesMapper;
import org.zou.web.mapper.BlogMapper;
import org.zou.web.mapper.UsersMapper;
import org.zou.web.model.Blog;
import org.zou.web.model.BlogArticles;
import org.zou.web.model.Comment;
import org.zou.web.mapper.CommentMapper;
import org.zou.web.model.Users;
import org.zou.web.service.ICommentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-06
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    private  final BlogMapper blogMapper;
    private final UsersMapper usersMapper;
    private final BlogArticlesMapper blogArticlesMapper;

    @Override
    @Transactional
    public CommentVo addComment(CommentDto commentDto) {
        Long blogId = commentDto.getBlId();
        // 获取博客信息
        BlogArticles blog =  blogArticlesMapper.selectOne(new LambdaQueryWrapper<BlogArticles>().eq(BlogArticles::getId,blogId));
        AssertUtil.Null(blog, 400, "博客不存在");
        // 父评论
        Long replyToCommentId = commentDto.getReplyToCommentId();

        if (replyToCommentId != null) {
            Comment parent = baseMapper.selectById(replyToCommentId);
            AssertUtil.Null(parent, 400, "回复的评论不存在");
            if (!Objects.equals(parent.getArticleId(), blogId)) {
                throw new BizException(400, "不能回复其他博客的评论");
            }
        }
        String content = commentDto.getContent();
        if (!StringUtils.hasText(content)) {
            throw new BizException(400, "评论内容不能为空");
        }
        Comment comment = new Comment();
//        OffsetDateTime now = OffsetDateTime.now();
//        comment.setCreatedAt(now);
//        comment.setUpdatedAt(now);
        comment.setArticleId(blogId);
        // 上一级评论 如果是顶级则保存为0
        replyToCommentId = replyToCommentId==null?0:replyToCommentId;
        comment.setParentId(replyToCommentId);
        comment.setCommentContent(content);
        Long userId = commentDto.getUserId();
        comment.setClientId(userId);
        baseMapper.insert(comment);


        CommentVo commentVo = new CommentVo();
        BeanUtils.copyProperties(comment, commentVo);
        commentVo.setReplyToCommentId(comment.getParentId());
        commentVo.setBlId(comment.getArticleId());
        commentVo.setUserId(comment.getClientId());
        commentVo.setContent(comment.getCommentContent());
        commentVo.setCreatedAt(comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null);
        commentVo.setUpdatedAt(comment.getUpdatedAt() != null ? comment.getUpdatedAt().toString() : null);
        commentVo.setLikes(comment.getLikeCount() != null ? comment.getLikeCount() : 0);
        commentVo.setIsLiked(false); // New comment, not liked yet

        // Set author
        Users author = usersMapper.selectById(userId);
        if (author != null) {
            AuthorVo authorVo = new AuthorVo();
            authorVo.setNickname(author.getNickname());
            authorVo.setAvatar(author.getImageUrl());
            commentVo.setAuthor(authorVo);
        }

        return commentVo;
    }
}
