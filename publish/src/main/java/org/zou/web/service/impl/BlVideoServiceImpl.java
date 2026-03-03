package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.zou.web.model.BlVideo;
import org.zou.web.mapper.BlVideoMapper;
import org.zou.web.service.IBlVideoService;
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
public class BlVideoServiceImpl extends ServiceImpl<BlVideoMapper, BlVideo> implements IBlVideoService {


    @Override
    public List<BlVideo> getViewList(List<Long> blogIds) {
        LambdaQueryWrapper<BlVideo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BlVideo::getBlogId,blogIds);
        return list(wrapper);
    }
}
