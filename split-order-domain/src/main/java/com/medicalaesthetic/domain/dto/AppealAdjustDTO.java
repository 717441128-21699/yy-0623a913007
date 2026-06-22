package com.medicalaesthetic.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class AppealAdjustDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long splitDetailId;

    private String currentConsultantCode;

    private String currentConsultantName;

    private BigDecimal currentSplitAmount;

    private String expectedConsultantCode;

    private String expectedConsultantName;

    private BigDecimal expectedSplitAmount;

    private String adjustReason;
}
