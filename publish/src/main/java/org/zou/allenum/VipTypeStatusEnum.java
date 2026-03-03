package org.zou.allenum;

import lombok.Getter;

@Getter
public enum VipTypeStatusEnum {
    ENABLE(1, "启用"),
    DISABLE(0, "停用");
    private final Integer code;
    private final String name;

    VipTypeStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
