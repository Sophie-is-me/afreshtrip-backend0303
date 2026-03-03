package org.zou.publish.controller;


import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.PublishDto;
import org.zou.dto.UserDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Accept;
import org.zou.publish.model.Publish;
import org.zou.publish.service.IAcceptService;
import org.zou.util.JwtUtilTwo;

/**
 * <p>
 * 接单表 前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
@RestController
@RequestMapping("/accept")
public class AcceptController {

    @Autowired
    private IAcceptService iAcceptService;

    @Autowired
    private JwtUtilTwo jwtUtilTwo;

    @PostMapping("/save")
    public AjaxResult save(@RequestBody Accept accept,    HttpServletRequest request) {
        // 1.检验前端传过来的数据
        UserDto user = jwtUtilTwo.getUser(request);
        // 接单者id
        accept.setAcceptorId(user.getId());
        // 接单者姓名
        accept.setAcceptorName(user.getWxName());
        Assert.isTrue(accept.getOrderId() !=null  ,"请选择订单");
        // 2.保存或修改
        iAcceptService.add(accept);
        return AjaxResult.success("接单成功");
    }


}
