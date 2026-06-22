package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderTypeEnum {

    NORMAL(1, "正常单"),
    REFUND(2, "退单"),
    MODIFY(3, "改单"),
    SUPPLEMENT(4, "补款");

    private final Integer code;
    private final String desc;

    public static OrderTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderTypeEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
