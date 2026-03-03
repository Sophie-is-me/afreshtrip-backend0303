package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *  博客分类表
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
@TableName("social.category")
@Data
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId
    private Long id;

    /**
     * 名称
     */
    private String name;



}
