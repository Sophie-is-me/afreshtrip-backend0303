package org.zou.web.service;

import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.UsersDto;
import org.zou.web.model.Users;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
public interface IUsersService extends IService<Users> {

    @Transactional
    Boolean updateProfile(UsersDto usersDto);

    Users getUserFeatures(Long userId);
}
