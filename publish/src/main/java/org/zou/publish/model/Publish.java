package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author zou
 * @since 2025-08-25
 */
@Data
@TableName("publish")
public class Publish implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 发布人微信ID
     */
    private Long publisherId;

    /**
     * 接单人微信ID
     */
    private Long assigneeId;

    /**
     * 发布场景1-代买 2-代拿 0-转卖 3-其他
     */
    private String sceneType;

    /**
     * 发布人微信昵称
     */
    private String publisher;

    /**
     * 接单人微信昵称
     */
    private String assigneer;

    /**
     * 发布人联系电话
     */
    private String phone;

    /**
     * 发布内容
     */
    private String content;

    /**
     * 接单人性别 1-男 2-女 0-不限
     */
    private String sex;

    /**
     * 本单金额
     */
    private BigDecimal amount;

    /**
     * 打赏金额
     */
    private BigDecimal tip;

    /**
     * 上传图片封面
     */
    private String cover;

    /**
     * 订单状态 0-待支付 1-待接单 2-已接单 3-完成
     */
    private String stauts;

    /**
     * 总计金额
     */
    private BigDecimal totalAmount;

    /**
     * 接单人联系电话
     */
    @TableField(exist = false)
    private String acceptPhone;

    /**
     *  目的地址
     */
    private String toAddress;

    /**
     * 发布人地址
     */
    private String fromAddress;

    /**
     * 件数
     */
    private Integer number;

    /**
     * 是否上楼
     */
    private String isFloor;

    /**
     * 是否大件
     */
    private String isBig;

    /**
     * 是否加急
     */
    private String isUrgent;

    /**
     * 线上还是线下 0-线上 1-线下
     */
    private String isOnLine;


}
