package org.zou.publish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.BaseDto;
import org.zou.publish.model.Address;
import org.zou.publish.mapper.AddressMapper;
import org.zou.publish.model.WxUser;
import org.zou.publish.service.IAddressService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.publish.service.IWxUserService;

/**
 * <p>
 * 地址表 服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements IAddressService {
    @Autowired
    private IWxUserService iWxUserService;
    /**
     * 新增或保存地址
     * @param address
     */
    @Override
    @Transactional
    public void saveAndUpdate(Address address) {
        if(address.getId()==null){
            // 新增
            save(address);
        }else {
            // 修改
            updateById(address);
        }

        // 更新默认地址
        if("1".equals(address.getIsDefault())){
            WxUser one = iWxUserService.getById(address.getUserId());
            one.setDefaultAddressId(address.getId());
            iWxUserService.updateById(one);

            // 将其他的地址都批量更新为0
            update(new LambdaUpdateWrapper<Address>()
                    .eq(Address::getUserId,address.getUserId())
                    .ne(Address::getId,address.getId())
                    .set(Address::getIsDefault,"0"));

        }
    }

    @Override
    public Page<Address> getList(BaseDto baseDto) {
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId,baseDto.getUserId());
        queryWrapper.orderByDesc(Address::getId);
        return page(new Page<>(baseDto.getPage(),baseDto.getPageSize()),queryWrapper);
    }
}
