package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BatchTypeEnum {

    DAILY_SPLIT(1, "日常拆单"),
    RECALCULATE(2, "重算拆单"),
    SUPPLEMENT_SPLIT(3, "补款拆单"),
    REFUND_RECALC(4, "退单重算"),
    MODIFY_RECALC(5, "改单重算");

    private final Integer code;
    private final String desc;

    public static BatchTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (BatchTypeEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
