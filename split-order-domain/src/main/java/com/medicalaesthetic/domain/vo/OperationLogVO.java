package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String logNo;

    private String traceId;

    private String bizType;

    private String bizTypeName;

    private String bizNo;

    private String operationType;

    private String operationTypeName;

    private String operationDesc;

    private String operatorCode;

    private String operatorName;

    private Integer operatorType;

    private String operatorTypeName;

    private String operatorIp;

    private String beforeData;

    private String afterData;

    private String diffData;

    private String requestParam;

    private String responseResult;

    private Long costTime;

    private Integer success;

    private String successName;

    private String errorMsg;

    private LocalDateTime createTime;
}
