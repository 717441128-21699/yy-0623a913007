package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ConsultantTypeEnum {

    FIRST_CONSULT(1, "首咨"),
    NETWORK(2, "网电"),
    ONSITE(3, "现场"),
    DOCTOR(4, "医生"),
    OPERATION(5, "运营");

    private final Integer code;
    private final String desc;

    public static ConsultantTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ConsultantTypeEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
