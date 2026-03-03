package org.zou.web.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.web.mapper.CategoryMapper;
import org.zou.web.mapper.VipTypeMapper;
import org.zou.web.model.Category;
import org.zou.web.model.VipType;
import org.zou.web.service.CategoryService;
import org.zou.web.service.IVipTypeService;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-10
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

}
