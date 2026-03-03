package org.zou.publish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.zou.dto.BaseDto;
import org.zou.publish.model.Address;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 地址表 服务类
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
public interface IAddressService extends IService<Address> {

    void saveAndUpdate(Address address);

    Page<Address> getList(BaseDto baseDto);
}
