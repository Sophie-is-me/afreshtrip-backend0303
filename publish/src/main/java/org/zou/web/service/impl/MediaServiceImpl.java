package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.web.mapper.BlImageMapper;
import org.zou.web.mapper.MediaMapper;
import org.zou.web.model.BlImage;
import org.zou.web.model.Media;
import org.zou.web.service.IBlImageService;
import org.zou.web.service.MediaService;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
@Service
public class MediaServiceImpl extends ServiceImpl<MediaMapper, Media> implements MediaService {

    @Override
    public List<Media> getImageList(List<Long> blogIds) {
        LambdaQueryWrapper<Media> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Media::getArticleId,blogIds);
        return list(wrapper);
    }
}
