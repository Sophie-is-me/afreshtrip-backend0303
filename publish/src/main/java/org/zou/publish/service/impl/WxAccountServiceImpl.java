package org.zou.publish.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.zou.publish.model.AccountDetails;
import org.zou.publish.model.WxAccount;
import org.zou.publish.mapper.WxAccountMapper;
import org.zou.publish.service.IAccountDetailsService;
import org.zou.publish.service.IWxAccountService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.publish.vo.AccountInfoVo;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 微信个人账户表 服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@Service
public class WxAccountServiceImpl extends ServiceImpl<WxAccountMapper, WxAccount> implements IWxAccountService {

    @Autowired
    private IAccountDetailsService accountDetailsService;
    @Override
    public WxAccount getByUserId(Long userId) {
        LambdaQueryWrapper<WxAccount> wxAccountLambdaQueryWrapper = new LambdaQueryWrapper<>();
        wxAccountLambdaQueryWrapper.eq(WxAccount::getUserId, userId);
        return getOne(wxAccountLambdaQueryWrapper);
    }

    @Override
    public AccountInfoVo getAccountInfo(WxAccount wxAccountDto) {
        WxAccount wxAccount = getByUserId(wxAccountDto.getUserId());
        AccountInfoVo accountInfoVo = new AccountInfoVo();
        if(wxAccount==null){
            return  accountInfoVo;
        }
        accountInfoVo.setAccountId(String.valueOf(wxAccount.getId()));
        accountInfoVo.setBalance(wxAccount.getBalance());
        List<AccountDetails> detailsList = accountDetailsService.getList(wxAccount.getId());
        accountInfoVo.setDetailsList(detailsList);
        if(CollectionUtil.isNotEmpty(detailsList)){
            detailsList.forEach(item->{
                if(item.getType().equals("1")){
                    accountInfoVo.setIncome(accountInfoVo.getIncome().add(item.getAmount()));
                }else{
                    accountInfoVo.setOutcome(accountInfoVo.getOutcome().add(item.getAmount()));
                }
            });
        }

        return accountInfoVo;
    }
}
