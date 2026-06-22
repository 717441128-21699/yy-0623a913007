package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProcessStatusEnum {

    PENDING_AUDIT(0, "待审核"),
    AUDITING(1, "审核中"),
    AUDIT_PASSED(2, "审核通过"),
    AUDIT_REJECTED(3, "审核拒绝"),
    APPEALING(4, "申诉中"),
    APPEAL_COMPLETED(5, "申诉处理完成");

    private final Integer code;
    private final String desc;

    public static ProcessStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ProcessStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
