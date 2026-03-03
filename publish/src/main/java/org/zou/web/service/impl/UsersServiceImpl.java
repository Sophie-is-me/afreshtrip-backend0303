package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.zou.dto.UsersDto;
import org.zou.web.mapper.UsersMapper;
import org.zou.web.model.Subscriptions;
import org.zou.web.model.Users;
import org.zou.web.service.ISubscriptionsService;
import org.zou.web.service.IUsersService;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements IUsersService {


    @Resource
    private ISubscriptionsService iSubscriptionsService;
    /**
     * 修改个人中心
     */
    @Transactional
    @Override
    public Boolean updateProfile(UsersDto usersDto){
        LambdaUpdateWrapper<Users> usersUpdateWrapper = new LambdaUpdateWrapper<>();
        usersUpdateWrapper.eq(Users::getId,usersDto.getUserId());
        usersUpdateWrapper.set(StringUtils.hasText(usersDto.getNickname()), Users::getNickname, usersDto.getNickname())
                .set(StringUtils.hasText(usersDto.getGender()), Users::getGender, usersDto.getGender())
                .set(StringUtils.hasText(usersDto.getImageurl()), Users::getImageUrl, usersDto.getImageurl())
                .set(usersDto.getBirthDate() != null, Users::getBirthDate, usersDto.getBirthDate())
                .set(StringUtils.hasText(usersDto.getPhone()), Users::getPhone, usersDto.getPhone())
                .set(Users::getEmail,usersDto.getEmail());
        // 更新
        return update(usersUpdateWrapper);
    }

    @Override
    public Users getUserFeatures(Long userId) {
        Users users = getById(userId);
        // 获取订阅信息
        Subscriptions subscriptions = iSubscriptionsService.getSubscripByUserId(userId);
        Long payType = 0L;
        if(subscriptions != null){
            payType = subscriptions.getLevelId();
            users.setStartTime(subscriptions.getStartsAt());
            users.setEndTime(subscriptions.getExpiresAt());
        }
        users.setPayType(payType);

        return users;
    }
}
