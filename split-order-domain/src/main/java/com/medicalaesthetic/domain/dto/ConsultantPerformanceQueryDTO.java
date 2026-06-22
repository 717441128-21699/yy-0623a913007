package com.medicalaesthetic.domain.dto;

import com.medicalaesthetic.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConsultantPerformanceQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String consultantCode;

    private String storeCode;

    private String brandCode;

    private Integer ownershipType;

    private String orderCode;

    private LocalDateTime dealStartTime;

    private LocalDateTime dealEndTime;

    private LocalDateTime calcStartTime;

    private LocalDateTime calcEndTime;

    private String statDimension;
}
