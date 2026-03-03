package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.zou.dto.BlogDto;
import org.zou.web.model.BlogLikes;
import org.zou.web.mapper.BlogLikesMapper;
import org.zou.web.service.IBlogLikesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
@Service
public class BlogLikesServiceImpl extends ServiceImpl<BlogLikesMapper, BlogLikes> implements IBlogLikesService {

    @Override
    public String isLike(BlogDto blogDto){
        String isLisk = "0";
        LambdaQueryWrapper<BlogLikes> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BlogLikes::getClientId,blogDto.getUserId());
        queryWrapper.eq(BlogLikes::getArticleId,blogDto.getBlId());
        List<BlogLikes> blogLikesList = list(queryWrapper);
        if(blogLikesList!=null && blogLikesList.size()>0){
            isLisk = "1";
        }
        return isLisk;
    }
}
