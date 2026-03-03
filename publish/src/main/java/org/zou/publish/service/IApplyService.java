package org.zou.publish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.zou.dto.BaseDto;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.publish.model.Apply;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 接单员申请表 服务类
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
public interface IApplyService extends IService<Apply> {

    void saveApply(Apply apply);

      Page<Apply> waitList(  BaseDto baseDto);

      Page<Apply> passList( UserDto user, BaseDto baseDto);

    Page<Apply> auditList(UserDto user, BaseDto baseDto);

    void audit(Apply apply);
}
