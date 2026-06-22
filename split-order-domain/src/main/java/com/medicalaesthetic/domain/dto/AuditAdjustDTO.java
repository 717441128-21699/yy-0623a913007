package com.medicalaesthetic.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class AuditAdjustDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long splitDetailId;

    private String consultantCode;

    private String consultantName;

    private BigDecimal originalSplitAmount;

    private BigDecimal adjustedSplitAmount;

    private BigDecimal originalSplitRatio;

    private BigDecimal adjustedSplitRatio;

    private String adjustReason;
}
