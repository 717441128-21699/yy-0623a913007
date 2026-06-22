package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AuditStatusEnum {

    PENDING(1, "待审核"),
    PASSED(2, "审核通过"),
    REJECTED(3, "审核拒绝"),
    WITHDRAWN(4, "已撤回");

    private final Integer code;
    private final String desc;

    public static AuditStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AuditStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
