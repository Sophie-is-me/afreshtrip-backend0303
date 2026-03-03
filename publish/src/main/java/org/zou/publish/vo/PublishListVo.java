package org.zou.publish.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PublishListVo {
    private Long id;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 发布时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 打赏金额
     */
    private BigDecimal tip;


    /**
     *  目的地址
     */
    private String toAddress;

    /**
     * 发布人地址
     */
    private String fromAddress;

    /**
     * 订单状态ID
     */
    private String stauts;

    /**
     * 订单状态中文
     */
    private String stautsName;
}
