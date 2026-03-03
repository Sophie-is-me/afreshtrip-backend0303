package org.zou.publish.service;

import org.zou.publish.model.WxAccount;
import com.baomidou.mybatisplus.extension.service.IService;
import org.zou.publish.vo.AccountInfoVo;

/**
 * <p>
 * 微信个人账户表 服务类
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
public interface IWxAccountService extends IService<WxAccount> {

    WxAccount getByUserId(Long userId);

    AccountInfoVo getAccountInfo(WxAccount wxAccount);

}
