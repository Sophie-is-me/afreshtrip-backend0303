package org.zou.publish.controller;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.WxAccount;
import org.zou.publish.service.IWxAccountService;
import org.zou.util.JwtUtilTwo;

/**
 * <p>
 * 微信个人账户表 前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@RestController
@RequestMapping("/account")
public class WxAccountController {

    @Autowired
    private IWxAccountService iWxAccountService;

    @Autowired
    private JwtUtilTwo jwtUtilTwo;

    @RequestMapping("/getAccount")
    public AjaxResult getAccount(@RequestBody WxAccount wxAccount, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        wxAccount.setUserId(user.getId());
        return AjaxResult.success(iWxAccountService.getAccountInfo(wxAccount),"个人账户返回信息");
    }

}
