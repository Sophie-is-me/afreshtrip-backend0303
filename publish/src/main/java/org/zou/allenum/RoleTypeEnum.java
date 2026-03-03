package org.zou.allenum;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum RoleTypeEnum {
    ROLE_USER("USER", "普通用户"),
    ROLE_ADMIN("ADMIN", "管理员"),
    ROLE_SUPER_ADMIN("SUPER_ADMIN", "超级管理员");

    private final String code;
    private final String name;

    RoleTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static RoleTypeEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(role -> role.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public String getCode() {
        return code;
    }

    public static boolean isValidRole(String code) {
        return fromCode(code) != null;
    }

    public boolean hasLowerOrEqualPrivilege(RoleTypeEnum other) {
        if (other == null) return false;
        
        switch (this) {
            case ROLE_SUPER_ADMIN:
                return true; // Super admin has all privileges
            case ROLE_ADMIN:
                return other == ROLE_ADMIN || other == ROLE_USER;
            case ROLE_USER:
                return other == ROLE_USER;
            default:
                return false;
        }
    }
}
