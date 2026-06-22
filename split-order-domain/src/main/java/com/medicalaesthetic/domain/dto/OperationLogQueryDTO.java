package com.medicalaesthetic.domain.dto;

import com.medicalaesthetic.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String traceId;

    private String bizType;

    private String bizNo;

    private String operationType;

    private String operatorCode;

    private Integer operatorType;

    private Integer success;

    private LocalDateTime createTimeStart;

    private LocalDateTime createTimeEnd;
}
