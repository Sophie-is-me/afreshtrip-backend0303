package org.zou.publish.service;

import org.zou.dto.UserDto;
import org.zou.publish.model.WxUser;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2025-08-28
 */
public interface IWxUserService extends IService<WxUser> {
    public UserDto getUserByOpenId(WxUser wxUserDto);
}
