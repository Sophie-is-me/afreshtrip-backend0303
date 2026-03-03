package org.zou.publish.controller;


import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.BaseDto;
import org.zou.dto.UserDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Accept;
import org.zou.publish.model.Apply;
import org.zou.publish.service.IApplyService;
import org.zou.util.JwtUtilTwo;

import java.time.LocalDateTime;

/**
 * <p>
 * 接单员申请表 前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@RestController
@RequestMapping("/apply")
public class ApplyController {

    @Autowired
    private JwtUtilTwo jwtUtilTwo;

    @Autowired
    private IApplyService iApplyService;

    /**
     *  保存 Apply
     */
    @PostMapping("/save")
    public AjaxResult save(@RequestBody Apply apply, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        apply.setWxUserId(user.getId());
        iApplyService.saveApply(apply);
        return AjaxResult.success("申请成功，等待审核");
    }

    /**
     * 审核操作
     */
    @PostMapping("/audit")
    public AjaxResult audit(@RequestBody Apply apply, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        apply.setAuditId(user.getId());
        apply.setAuditUser(user.getWxName());
        apply.setAuditTime(LocalDateTime.now());
        iApplyService.audit( apply);
        return AjaxResult.success("审核完成");
    }

    /**
     * 查询审核列表=已审核 Apply
     */
    @PostMapping("/passList")
    public AjaxResult passList(@RequestBody BaseDto baseDto, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        return AjaxResult.success(iApplyService.passList(user,baseDto),"查询审核列表");
    }

    /**
     * 查询审核列表=未审核 Apply
     */
    @PostMapping("/waitList")
    public AjaxResult waitList(@RequestBody BaseDto baseDto, HttpServletRequest request) {
        return AjaxResult.success(iApplyService.waitList(baseDto),"查询待审核列表");
    }

    /**
     * 查询审核列表 Apply
     */
    @PostMapping("/getList")
    public AjaxResult getList(@RequestBody BaseDto baseDto, HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        return AjaxResult.success(iApplyService.auditList(user,baseDto),"查询待审核列表");
    }


    /**
     * 通过id获取数据
     */
    @PostMapping("getById")
    public AjaxResult getById(@RequestBody Apply apply) {
        Apply one = iApplyService.getById(apply.getId());
        return AjaxResult.success(one,"获取成功");
    }

    /**
     * 通过用户ID获取数据
     */
    @PostMapping("getByUserId")
    public AjaxResult getByUserId(  HttpServletRequest request  ) {
        UserDto user = jwtUtilTwo.getUser(request);
        Apply one = iApplyService.getOne(new LambdaQueryWrapper<Apply>().eq(Apply::getWxUserId,user.getId()));
        return AjaxResult.success(one,"获取成功");
    }


}
