package org.zou.dto;

import lombok.Data;
@Data
public class PublishDto   {
    /**
     * 发布人ID
     */
    private Long publisherId;

    /**
     *  当前页
     */
    private Integer page;


    /**
     * 当页条数
     */
    private Integer size;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单状态 0-待接单 1-已接单 2-完成
     */
    private String stauts;

    /**
     * 发布人评价
     */
    private String publisherComment;

    /**
     * 发布人打分
     */
    private Integer publisherRating;

    /**
     * 类型 0= 全部 1=我的
     */
    private String type;

    /**
     * 接单人ID
     */
    private Long acceptorId;

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单的类型
     */
    private String typeId;

    /**
     * 性别
     */
    private String sex;

    /**
     * 是否我要接单- 1表示是
     */
    private String isAccept;
}
