package org.zou.publish.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.model.Accept;
import org.zou.publish.mapper.AcceptMapper;
import org.zou.publish.model.Publish;
import org.zou.publish.service.IAcceptService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.publish.service.IPublishService;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 接单表 服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
@Service
public class AcceptServiceImpl extends ServiceImpl<AcceptMapper, Accept> implements IAcceptService {
    @Autowired
    private IPublishService publishService;

    /**
     * 接单操作
     * @param accept
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Accept accept) {
        // 订单是否存在
        Publish publish = publishService.getById(accept.getOrderId());
        Assert.isTrue(publish!=null,"该订单不存在,请重新接单");
        Assert.isFalse(accept.getAcceptorId().equals(publish.getPublisherId()),"自己不能接自己的单");
        accept.setPublisherId(publish.getPublisherId());
        // 判断这个订单是否已被接
        List<Accept> acceptList = getAccept(accept);
        Assert.isTrue(CollUtil.isEmpty(acceptList),"该订单已被接单，无法接单");
        accept.setCreateTime(LocalDateTime.now());
        save(accept);
        // 更新订单状态
        Publish updatePublish = new Publish();
        updatePublish.setId(publish.getId());
        updatePublish.setUpdateTime(LocalDateTime.now());
        // 1=已结单
        updatePublish.setStauts(OrderStauts.ORDERSTATUS_ACCEPTED);
        updatePublish.setAssigneeId(accept.getAcceptorId());
        updatePublish.setAssigneer(accept.getAcceptorName());
        publishService.updateById(updatePublish);
    }

    /**
     * 查询
     * @param accept
     * @return
     */
    private List<Accept> getAccept(Accept accept){
        LambdaQueryWrapper<Accept> queryWrapper = new LambdaQueryWrapper<>();
        if(accept.getOrderId()!=null){
            queryWrapper.eq(Accept::getOrderId,accept.getOrderId());
        }
        return list(queryWrapper);
    }
}
