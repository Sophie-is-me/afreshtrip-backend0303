package org.zou.publish.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.zou.dto.UserDto;
import org.zou.publish.model.WxUser;
import org.zou.publish.mapper.WxUserMapper;
import org.zou.publish.service.IWxUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.util.JwtUtilTwo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-08-28
 */
@Service
public class WxUserServiceImpl extends ServiceImpl<WxUserMapper, WxUser> implements IWxUserService {

    @Autowired
    private JwtUtilTwo jwtUtilTwo;
    /**
     * 用户登录后查询是否注册，如果未注册直接插入表 wxuser ,返回token
     */
    @Override
    public UserDto getUserByOpenId(WxUser wxUserDto) {
        String loginIp = wxUserDto.getLoginIp();
        // 通过wxId取查询用户信息
        LambdaQueryWrapper<WxUser> queryWrapper = getQueryWrapper(wxUserDto);
        List<WxUser> userlist = list(queryWrapper);
        LocalDateTime now = LocalDateTime.now();
        wxUserDto.setLoginDate(now);
        // 如果为空
        if (CollUtil.isEmpty(userlist)) {
            // 注册用户
            save(wxUserDto);
        }else{
            // 获取用户数据
            wxUserDto = userlist.get(0);
            // 更新下最新一次登录日期
            wxUserDto.setLoginDate( now);
            wxUserDto.setLoginIp(loginIp);
            updateById(wxUserDto);
        }
        UserDto userDto = new UserDto();
        setUserDto(userDto, wxUserDto);
        // 生产token
        String token = jwtUtilTwo.createToken(userDto);
        userDto.setToken(token);
        return userDto;
    }



    private static void setUserDto(UserDto userDto, WxUser wxUser) {
        userDto.setId(wxUser.getId());
        userDto.setWxName(wxUser.getWxName());
        userDto.setPassword(wxUser.getPassword());
        userDto.setSex(wxUser.getSex());
        userDto.setPhone(wxUser.getPhone());
        userDto.setWxId(wxUser.getWxId());

    }

    private LambdaQueryWrapper<WxUser> getQueryWrapper(WxUser wxUser) {
        LambdaQueryWrapper<WxUser> queryWrapper = new LambdaQueryWrapper<>();
        if(wxUser.getWxId()!=null){
            queryWrapper.eq(WxUser::getWxId, wxUser.getWxId());
        }
        return queryWrapper;
    }

}
