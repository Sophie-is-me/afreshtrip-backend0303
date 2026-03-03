package org.zou.publish.constant;

public class OrderStauts {

    /**
     * 待付款
     */
    public static final String ORDERSTATUS_APYING = "0";


    /**
     * 已发布(已支付）
     */
    public static final String ORDERSTATUS_PUBLISHED = "1";

    /**
     *  已取消
     */
    public static final String ORDERSTATUS_CANCELLED = "-1";

    /**
     * 已接单
     */
    public static final String ORDERSTATUS_ACCEPTED = "2";

    /**
     * 确认接单完成
     */
    public static final String ORDERSTATUS_ENTER = "3";

    /**
     * 已完成 4
     */
    public static final String ORDERSTATUS_DONE = "4";

    /**
     * 申请状态 0-已申请
     */
    public static final String APPLY_STATUS_WAIT = "0";

    /**
     * 申请状态 1-已通过
     */
    public static final String APPLY_STATUS_PASS = "1";

    /**
     * 申请状态 -1- 全部
     */
    public static final String APPLY_STATUS_ALL = "-1";

    /**
     * 操作类型 1-入账
     */
    public static final String OPERATION_TYPE_IN = "1";

    /**
     * 操作类型  2-提现
     */
    public static final String OPERATION_TYPE_OUT = "2";

    /**
     * 操作类型  3-扣回
     */
    public static final String OPERATION_TYPE_BACK = "3";
}
