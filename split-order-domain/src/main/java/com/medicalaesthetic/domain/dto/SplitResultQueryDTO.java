package com.medicalaesthetic.domain.dto;

import com.medicalaesthetic.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class SplitResultQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String splitNo;

    private String orderCode;

    private String splitBatchNo;

    private Integer processStatus;

    private Integer isManualProcess;

    private String consultantCode;

    private String storeCode;

    private String brandCode;

    private String abnormalCode;

    private LocalDateTime calcStartTime;

    private LocalDateTime calcEndTime;
}
