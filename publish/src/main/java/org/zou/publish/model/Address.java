package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 地址表
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@Data
@TableName("address")
public class Address implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 接单ID
     */
    @TableId(type = IdType.NONE)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 是否默认地址 0-非 1-默认
     */
    private String isDefault;

    /**
     * 是否校园内外 0-内 1-外
     */
    private String inOut;

    /**
     * 几校区
     */
    private String area;

    /**
     * 幢/号楼
     */
    private String building;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 楼层
     */
    private String floor;

    /**
     * 楼层
     */
    private String floorIndex;

    /**
     * 选择地点 index
     */
    private String  areaIndex;

}
