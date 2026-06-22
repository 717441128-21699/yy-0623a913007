package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AppealStatusEnum {

    PENDING(1, "待处理"),
    PROCESSING(2, "处理中"),
    HANDLED(3, "已处理"),
    REJECTED(4, "已驳回"),
    WITHDRAWN(5, "已撤回");

    private final Integer code;
    private final String desc;

    public static AppealStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AppealStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
