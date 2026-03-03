package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.zou.web.model.BlImage;
import org.zou.web.mapper.BlImageMapper;
import org.zou.web.model.BlVideo;
import org.zou.web.service.IBlImageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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
public class BlImageServiceImpl extends ServiceImpl<BlImageMapper, BlImage> implements IBlImageService {

    @Override
    public List<BlImage> getImageList(List<Long> blogIds) {
        LambdaQueryWrapper<BlImage> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BlImage::getBlogId,blogIds);
        return list(wrapper);
    }
}
