package com.datagenie.common.enums;

import lombok.Getter;

/**
 * 用户状态枚举
 */
@Getter
public enum UserStatusEnum implements BaseEnum {

    ACTIVE(1, "启用"),
    INACTIVE(0, "禁用"),
    LOCKED(-1, "锁定");

    private final Integer code;
    private final String description;

    UserStatusEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }
}
