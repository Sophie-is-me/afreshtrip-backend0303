package org.zou.publish.service;

import org.zou.publish.model.AccountDetails;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
public interface IAccountDetailsService extends IService<AccountDetails> {

    List<AccountDetails> getList(Long id);
}
