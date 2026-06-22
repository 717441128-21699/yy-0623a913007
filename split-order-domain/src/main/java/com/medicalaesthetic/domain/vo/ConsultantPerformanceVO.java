package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ConsultantPerformanceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String consultantCode;

    private String consultantName;

    private Integer consultantType;

    private String consultantTypeName;

    private String storeCode;

    private String storeName;

    private String brandCode;

    private String brandName;

    private Integer ownershipType;

    private String ownershipTypeName;

    private Integer orderCount;

    private Integer itemCount;

    private BigDecimal totalSplitAmount;

    private BigDecimal totalPerformanceAmount;

    private BigDecimal totalBaseAmount;

    private BigDecimal avgSplitRatio;

    private Integer crossStoreCount;

    private BigDecimal crossStoreAmount;

    private String statPeriod;

    private LocalDateTime statTime;
}
