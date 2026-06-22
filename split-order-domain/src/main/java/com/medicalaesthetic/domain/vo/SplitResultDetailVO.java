package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SplitResultDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String splitNo;

    private String orderCode;

    private Long orderItemId;

    private String consultantCode;

    private String consultantName;

    private Integer consultantType;

    private String consultantTypeName;

    private String storeCode;

    private String storeName;

    private Integer ownershipType;

    private String ownershipTypeName;

    private String ruleCode;

    private String ruleName;

    private BigDecimal splitRatio;

    private BigDecimal splitAmount;

    private BigDecimal performanceAmount;

    private BigDecimal baseAmount;

    private Integer isCrossStore;

    private String performanceStoreCode;

    private String performanceStoreName;

    private Integer sortOrder;

    private String remark;

    private LocalDateTime createTime;
}
