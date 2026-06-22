package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderSimpleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String orderCode;

    private Integer orderType;

    private String orderTypeName;

    private Integer orderStatus;

    private String orderStatusName;

    private String brandCode;

    private String brandName;

    private String storeCode;

    private String storeName;

    private String customerCode;

    private String customerName;

    private String customerPhone;

    private LocalDateTime dealTime;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal actualAmount;

    private Integer customerSource;

    private String customerSourceName;

    private Integer isFirstDeal;

    private Integer isCrossStore;

    private Integer splitStatus;

    private String splitStatusName;
}
