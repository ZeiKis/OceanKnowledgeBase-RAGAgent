package com.zekai.aidemo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    USER(0, "普通用户"),
    ADMIN(1, "管理员");

    private final Integer code;
    private final String desc;

    public static UserRole fromCode(Integer code) {
        if (code == null) return USER;
        for (UserRole role : values()) {
            if (role.getCode().equals(code)) return role;
        }
        return USER;
    }
}
