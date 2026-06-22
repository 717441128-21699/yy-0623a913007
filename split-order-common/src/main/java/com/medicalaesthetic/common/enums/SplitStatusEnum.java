package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SplitStatusEnum {

    PENDING(0, "待拆单"),
    PROCESSING(1, "拆单中"),
    COMPLETED(2, "拆单完成"),
    NEED_MANUAL(3, "待人工处理"),
    FAILED(4, "拆单失败");

    private final Integer code;
    private final String desc;

    public static SplitStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SplitStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
