package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 接单员申请表
 * </p>
 *
 * @author zou
 * @since 2025-09-20
 */
@Data
@TableName("apply")
public class Apply implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.NONE)
    private Long id;

    /**
     * 姓名
     */
    private String name;

    /**
     * 证件号
     */
    private String code;

    /**
     * 上传
     */
    private String codeimgid;

    /**
     * 申请时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 状态 0-已申请 1-已审核
     */
    private String stauts;

    /**
     * 微信用户ID
     */
    private Long wxUserId;

    /**
     * 审核人
     */
    private String auditUser;

    /**
     * 审核人Id
     */
    private Long auditId;

    /**
     * 手机
     */
    private String phone;


}
