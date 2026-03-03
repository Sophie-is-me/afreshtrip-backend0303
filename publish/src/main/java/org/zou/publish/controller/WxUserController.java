package org.zou.publish.controller;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.WxUser;
import org.zou.publish.service.IWxUserService;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-08-28
 */
@RestController
@RequestMapping("/wxUser")
public class WxUserController {
    @Autowired
    private IWxUserService wxUserService;

    /**
     * 微信登录接口
     * @param wxUser
     * @return
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody WxUser wxUser) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        wxUser.setLoginIp(request.getRemoteAddr());
        UserDto user = wxUserService.getUserByOpenId(wxUser);
        return AjaxResult.success( user,"登录成功");
    }
}
