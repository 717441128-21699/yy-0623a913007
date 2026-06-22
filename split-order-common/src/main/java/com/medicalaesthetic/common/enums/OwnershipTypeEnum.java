package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OwnershipTypeEnum {

    FIRST_CONSULT(1, "首咨"),
    NETWORK_INVITE(2, "网电邀约"),
    ONSITE_CONSULT(3, "现场面诊"),
    DOCTOR_CONVERT(4, "医生转化"),
    CROSS_STORE_REPEAT(5, "跨店复购");

    private final Integer code;
    private final String desc;

    public static OwnershipTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OwnershipTypeEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
