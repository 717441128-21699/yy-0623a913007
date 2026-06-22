package com.medicalaesthetic.domain.dto;

import com.medicalaesthetic.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class BatchProcessQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String batchNo;

    private Integer batchType;

    private Integer processStatus;

    private String brandCode;

    private String storeCode;

    private LocalDate batchDateStart;

    private LocalDate batchDateEnd;

    private LocalDateTime processStartTime;

    private LocalDateTime processEndTime;
}
