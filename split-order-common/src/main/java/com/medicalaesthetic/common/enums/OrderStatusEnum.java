package com.medicalaesthetic.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    UNPAID(1, "待付款"),
    PAID(2, "已付款"),
    COMPLETED(3, "已完成"),
    REFUNDED(4, "已退单"),
    CANCELLED(5, "已取消");

    private final Integer code;
    private final String desc;

    public static OrderStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatusEnum e : values()) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        return null;
    }
}
