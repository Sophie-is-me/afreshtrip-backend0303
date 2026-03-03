package org.zou.publish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.zou.publish.model.AccountDetails;
import org.zou.publish.mapper.AccountDetailsMapper;
import org.zou.publish.service.IAccountDetailsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@Service
public class AccountDetailsServiceImpl extends ServiceImpl<AccountDetailsMapper, AccountDetails> implements IAccountDetailsService {

    @Override
    public List<AccountDetails> getList(Long id) {
        LambdaQueryWrapper<AccountDetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AccountDetails::getAccountId, id);
        return list(queryWrapper);

    }
}
