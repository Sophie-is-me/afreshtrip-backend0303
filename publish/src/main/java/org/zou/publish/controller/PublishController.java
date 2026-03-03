package org.zou.publish.controller;


import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.PublishDto;
import org.zou.dto.UserDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Publish;
import org.zou.publish.model.WxUser;
import org.zou.publish.service.IPublishService;
import org.zou.publish.service.IWxUserService;
import org.zou.util.JwtUtilTwo;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author zou
 * @since 2025-08-25
 */
@RestController
@RequestMapping("/publish")
public class PublishController {
    @Autowired
    private IPublishService publishService;

    @Autowired
    private JwtUtilTwo jwtUtilTwo;

    @Autowired
    private IWxUserService iWxUserService;

    /**
     * 发布订单
     * @param publish
     * @param request
     * @return
     */
    @PostMapping("/save")
    public AjaxResult save(@RequestBody Publish publish,   HttpServletRequest request) {
        // 1.检验前端传过来的数据
//        Assert.notBlank(publish.getPhone(),"phone:联系电话必填");
//        Assert.notBlank(publish.getPublisherId()  ,"发布者必填");
//        Assert.notBlank(publish.getPublisher(),"发布者必填");
//        Assert.notBlank(publish.getContent(),"内容必填");
        Assert.notBlank(publish.getSceneType()  ,"场景必选");
        Assert.isFalse( publish.getTip()==null,"打赏金额必填");
        Assert.notBlank(publish.getSex(),"请选择接收者性别");
        UserDto user = jwtUtilTwo.getUser(request);
        publish.setPublisherId(user.getId());
        publish.setPublisher(user.getWxName());
        publish.setPhone(user.getPhone());
        // 2.保存或修改
        publishService.saveAndUpdate(publish);

        return AjaxResult.success(publish,"保存成功");
    }

    /**
     * 支付订单 =1
     * @param publishDto
     * @return
     */
    @PostMapping("/doPay")
    public AjaxResult doPay(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        Assert.isTrue(publishDto.getOrderId()!=null,"请选择订单");
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setPublisherId(user.getId());
        // 已支付状态= 1
        publishDto.setStauts(OrderStauts.ORDERSTATUS_PUBLISHED);
        publishService.payStatus(publishDto);
        return AjaxResult.success("支付订单成功");
    }


    /**
     * 不分页
     * @param publish
     * @return
     */
    @PostMapping("/myPublishList")
    public AjaxResult myPublishList(@RequestBody Publish publish) {
        List<Publish> publishList = publishService.myPublishList(publish);
        return AjaxResult.success(publishList,"返回成功");
    }



    /**
     * 等待接单列表
     * @param publishDto
     * @return
     */
    @PostMapping("/canAcceptPage")
    public AjaxResult canAcceptPage(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        Integer currentPage = publishDto.getPage()!=null ? publishDto.getPage():1;
        Integer size = publishDto.getSize()!=null?publishDto.getSize(): 10;
        publishDto.setStauts(OrderStauts.ORDERSTATUS_PUBLISHED);
        Page<Publish> page = new Page<>(currentPage,size);
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setSex(user.getSex());
        publishDto.setIsAccept("1");
        publishDto.setPublisherId(user.getId());
        return AjaxResult.success(publishService.myPublishListPageNew(publishDto,page),"返回成功");
    }

    /**
     * 我的接单列表
     */
    @PostMapping("/getAcceptList")
    public AjaxResult getAcceptList(@RequestBody PublishDto publishDto, HttpServletRequest request) {
        Integer currentPage = publishDto.getPage()!=null ? publishDto.getPage():1;
        Integer size = publishDto.getSize()!=null?publishDto.getSize(): 10;
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setAcceptorId(user.getId());
        Page<Publish> page = new Page<>(currentPage,size);
        return AjaxResult.success(publishService.myPublishListPage(publishDto,page),"返回成功");
    }

    @PostMapping("/getDetail")
    public AjaxResult getDetail(@RequestBody PublishDto publishDto, HttpServletRequest request) {
        Publish publish = publishService.getById(publishDto.getId());
        Long assigneeId = publish.getAssigneeId();
        if(assigneeId!=null){
            WxUser wxUser = iWxUserService.getById(assigneeId);
            publish.setAcceptPhone(wxUser.getPhone());
        }
        return AjaxResult.success(publish,"返回成功");
    }




    /**
     * 分页
     * @param publishDto
     * @return
     */
    @PostMapping("/myPublishPage")
    public AjaxResult myPublishList(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        if("1".equals(publishDto.getType())){
            UserDto user = jwtUtilTwo.getUser(request);
            publishDto.setPublisherId(user.getId());
//            publishDto.setSex(user.getSex());
        }
        Integer currentPage = publishDto.getPage()!=null ? publishDto.getPage():1;
        Integer size = publishDto.getSize()!=null?publishDto.getSize(): 10;

        Page<Publish> page = new Page<>(currentPage,size);
        return AjaxResult.success(publishService.myPublishListPage(publishDto,page),"返回成功");
    }


    /**
     *  =2
     * @param publishDto
     * @return
     */
    @PostMapping("/enterOrder")
    public AjaxResult enterOrder(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setAcceptorId(user.getId());
        publishDto.setStauts(OrderStauts.ORDERSTATUS_ENTER);
        Assert.isTrue(publishDto.getOrderId()!=null,"请选择订单");
        publishService.enterOrderStatus(publishDto);
        return AjaxResult.success("完成订单成功");
    }

    /**
     * 完成订单 =2 新增账户记录和更新账户余额
     * @param publishDto
     * @return
     */
    @PostMapping("/complete")
    public AjaxResult complete(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setPublisherId(user.getId());
        publishDto.setStauts(OrderStauts.ORDERSTATUS_DONE);
        Assert.isTrue(publishDto.getOrderId()!=null,"请选择订单");
        publishService.updateOrderStatus(publishDto);
        return AjaxResult.success("完成订单成功");
    }

    /**
     * 取消订单 =3
     * @param publishDto
     * @return
     */
    @PostMapping("/cancel")
    public AjaxResult cancel(@RequestBody PublishDto publishDto,HttpServletRequest request) {
        UserDto user = jwtUtilTwo.getUser(request);
        publishDto.setPublisherId(user.getId());
        // 订单状态取消
        publishDto.setStauts(OrderStauts.ORDERSTATUS_CANCELLED);
        Assert.isTrue(publishDto.getOrderId()!=null,"请选择订单");
        publishService.cancel(publishDto);
        return AjaxResult.success("取消订单成功");
    }



}
