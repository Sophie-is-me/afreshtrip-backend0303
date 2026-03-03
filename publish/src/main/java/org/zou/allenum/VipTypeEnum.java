package org.zou.allenum;
import lombok.Getter;


@Getter
public enum VipTypeEnum {

    VIP_WEEK("VIP_WEEK", "周卡会员"),
    VIP_MONTH("VIP_MONTH", "月卡会员"),
    VIP_QUARTER("VIP_QUARTER", "季度会员"),
    VIP_YEAR("VIP_YEAR", "年卡会员");


    private final String code;    // 与数据库 type_code 对应
    private final String name;    // 与数据库 type_name 对应

    VipTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
