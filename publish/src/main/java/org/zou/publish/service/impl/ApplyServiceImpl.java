package org.zou.publish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.zou.App;
import org.zou.dto.BaseDto;
import org.zou.dto.UserDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.model.Apply;
import org.zou.publish.mapper.ApplyMapper;
import org.zou.publish.model.WxAccount;
import org.zou.publish.model.WxUser;
import org.zou.publish.service.IApplyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.publish.service.IWxAccountService;
import org.zou.publish.service.IWxUserService;

import java.time.LocalDateTime;

/**
 * <p>
 * 接单员申请表 服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@Service
public class ApplyServiceImpl extends ServiceImpl<ApplyMapper, Apply> implements IApplyService {

    @Autowired
    private IWxUserService iWxUserService;

    @Autowired
    private IWxAccountService iWxAccountService;



    @Override
    public void saveApply(Apply apply) {
        apply.setCreateTime(LocalDateTime.now());
        // 保存申请
        save(apply);
    }

    @Override
    public Page<Apply> waitList(  BaseDto baseDto) {
        Page<Apply> page = new Page<>(baseDto.getPage(),baseDto.getPageSize());
        LambdaQueryWrapper<Apply> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.eq(Apply::getStauts, OrderStauts.APPLY_STATUS_WAIT);
        page = page(page, queryWrapper);
        return page;
    }

    @Override
    public Page<Apply> passList( UserDto user, BaseDto baseDto) {
        Page<Apply> page = new Page<>(baseDto.getPage(),baseDto.getPageSize());
        LambdaQueryWrapper<Apply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Apply::getStauts, OrderStauts.APPLY_STATUS_PASS);
        page = page(page, queryWrapper);
        return page;
    }

    /**
     * 审核列表
     * @param user
     * @param baseDto
     * @return
     */
    @Override
    public Page<Apply> auditList(UserDto user, BaseDto baseDto) {
        Page<Apply> page = new Page<>(baseDto.getPage(),baseDto.getPageSize());
        LambdaQueryWrapper<Apply> queryWrapper = new LambdaQueryWrapper<>();
        if(!OrderStauts.APPLY_STATUS_ALL.equals(baseDto.getStatus())){
            queryWrapper.eq(Apply::getStauts, baseDto.getStatus());
        }
        if(OrderStauts.APPLY_STATUS_PASS.equals(baseDto.getStatus())){
            queryWrapper.eq(Apply::getAuditId, user.getId());
        }
        page = page(page, queryWrapper);
        return page;
    }

    /**
     * 审核
     * @param apply
     */
    @Override
    @Transactional
    public void audit(Apply apply) {
        // 通过id查询是否已经被审核
        Apply byId = getById(apply.getId());
        if(byId != null && !OrderStauts.APPLY_STATUS_WAIT.equals(byId.getStauts())){
            throw new RuntimeException("该申请已经审核过了");
        }

        // 更新用户表
        WxUser wxUser = new WxUser();
        wxUser.setId(byId.getWxUserId());
        wxUser.setApplyId(apply.getId());
        iWxUserService.updateById(wxUser);
        updateById(apply);

        // 审核通过后，自动在 accounts 表中为该接单员创建一条记录
        LocalDateTime now = LocalDateTime.now();
        WxAccount wxAccount = new WxAccount();
        wxAccount.setUserId(byId.getWxUserId());
        wxAccount.setCreateTime(now);
        wxAccount.setUpdateTime(now);
        iWxAccountService.save(wxAccount);

    }


}
