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
import org.zou.dto.BaseDto;
import org.zou.dto.PublishDto;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Accept;
import org.zou.publish.model.Address;
import org.zou.publish.service.IAddressService;
import org.zou.util.JwtUtilTwo;

/**
 * <p>
 * 地址表 前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private JwtUtilTwo jwtUtilTwo;

    @Autowired
    private IAddressService  iAddressService;


    @PostMapping("/save")
    public AjaxResult save(@RequestBody Address address, HttpServletRequest request) {
        // 1.检验前端传过来的数据
        UserDto user = jwtUtilTwo.getUser(request);
        Assert.isTrue(address.getArea() !=null  ,"请选择校区");
        Assert.isTrue(address.getBuilding() !=null  ,"请选择楼栋");
        Assert.notBlank(address.getAddress()  ,"请填写详细地址");
        Assert.notBlank(address.getPhone(),"请输入联系电话");
        Assert.notBlank(address.getName(),"请输入联系人姓名");
        // 登录用户ID
        address.setUserId(user.getId());
        // 2.保存或修改
        iAddressService.saveAndUpdate(address);
        return AjaxResult.success("保存成功");
    }

    @PostMapping("/getList")
    public AjaxResult getList(@RequestBody BaseDto baseDto, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        baseDto.setUserId(user.getId());
        Page< Address>  page = iAddressService.getList(baseDto);
        return AjaxResult.success(page ,"查询成功");
    }

    @PostMapping("/getById")
    public AjaxResult getById(@RequestBody Address address) {
        Address one = iAddressService.getById(address.getId());
        return AjaxResult.success(one ,"查询成功");
    }
}
