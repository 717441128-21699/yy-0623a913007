package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RuleTypeEnum {

    FIRST_CONSULT("FIRST_CONSULT", "首咨保护"),
    NETWORK_INVITE("NETWORK_INVITE", "网电邀约"),
    ONSITE_CONSULT("ONSITE_CONSULT", "现场面诊"),
    DOCTOR_CONVERT("DOCTOR_CONVERT", "医生转化"),
    CROSS_STORE("CROSS_STORE", "跨店复购"),
    CUSTOM("CUSTOM", "自定义");

    private final String code;
    private final String desc;

    public static RuleTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (RuleTypeEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
