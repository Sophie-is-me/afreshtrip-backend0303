package org.zou.publish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.zou.dto.PublishDto;
import org.zou.publish.model.Publish;
import com.baomidou.mybatisplus.extension.service.IService;
import org.zou.publish.vo.PublishListVo;

import java.util.List;

/**
 * <p>
 *  服务类--发布信息
 * </p>
 *
 * @author zou
 * @since 2025-08-25
 */
public interface IPublishService extends IService<Publish> {
    /**
     * 保存或更新发布信息
     * @param publish
     */
    void saveAndUpdate(Publish publish);

    /**
     * 查看自己的数据
     * @param publish
     * @return
     */
    List<Publish> myPublishList(Publish publish);

    Page<PublishListVo> myPublishListPageNew(PublishDto publishDto, Page<Publish> page);

    Page<Publish> myPublishListPage(PublishDto publishDto, Page<Publish> page);

    void updateOrderStatus(PublishDto publishDto);

    void payStatus(PublishDto publishDto);
    void cancel(PublishDto publishDto);

    void enterOrderStatus(PublishDto publishDto);

}
