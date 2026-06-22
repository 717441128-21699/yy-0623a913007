package com.medicalaesthetic.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    PARAM_ERROR(400, "参数错误"),
    PARAM_MISSING(401, "参数缺失"),
    PARAM_INVALID(402, "参数无效"),

    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "方法不允许"),

    DATA_NOT_FOUND(1001, "数据不存在"),
    DATA_ALREADY_EXIST(1002, "数据已存在"),
    DATA_STATUS_ERROR(1003, "数据状态错误"),

    ORDER_NOT_FOUND(2001, "订单不存在"),
    ORDER_STATUS_ERROR(2002, "订单状态错误"),
    ORDER_ALREADY_SPLIT(2003, "订单已拆单"),

    CUSTOMER_NOT_FOUND(2101, "顾客不存在"),
    CUSTOMER_SOURCE_MISSING(2102, "顾客来源缺失"),

    CONSULTANT_NOT_FOUND(2201, "咨询师不存在"),
    CONSULTANT_ROLE_CONFLICT(2202, "咨询师角色冲突"),

    RULE_NOT_FOUND(2301, "拆单规则不存在"),
    RULE_MATCH_CONFLICT(2302, "规则匹配冲突"),
    RULE_NOT_MATCHED(2303, "未匹配到规则"),

    SPLIT_CALC_ERROR(2401, "拆单计算异常"),
    SPLIT_AMOUNT_MISMATCH(2402, "拆单金额不匹配"),
    SPLIT_NEED_MANUAL(2403, "需要人工处理"),

    AUDIT_NOT_FOUND(2501, "审核记录不存在"),
    AUDIT_STATUS_ERROR(2502, "审核状态错误"),
    AUDIT_ALREADY_DONE(2503, "审核已完成"),

    APPEAL_NOT_FOUND(2601, "申诉不存在"),
    APPEAL_STATUS_ERROR(2602, "申诉状态错误"),

    FINANCE_SYNC_ERROR(2701, "财务同步失败"),

    BATCH_NOT_FOUND(2801, "批次不存在"),
    BATCH_PROCESSING(2802, "批次处理中"),

    LOCK_ACQUIRE_FAIL(3001, "获取锁失败"),

    SYSTEM_ERROR(9999, "系统异常");

    private final Integer code;
    private final String message;
}
