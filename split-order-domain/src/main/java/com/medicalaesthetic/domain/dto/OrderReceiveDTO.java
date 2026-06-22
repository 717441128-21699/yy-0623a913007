package com.medicalaesthetic.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderReceiveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "订单号不能为空")
    private String orderCode;

    private String originalOrderCode;

    @NotNull(message = "订单类型不能为空")
    private Integer orderType;

    @NotNull(message = "订单状态不能为空")
    private Integer orderStatus;

    @NotBlank(message = "品牌编码不能为空")
    private String brandCode;

    @NotBlank(message = "品牌名称不能为空")
    private String brandName;

    @NotBlank(message = "门店编码不能为空")
    private String storeCode;

    @NotBlank(message = "门店名称不能为空")
    private String storeName;

    @NotBlank(message = "顾客编码不能为空")
    private String customerCode;

    private String customerName;

    private String customerPhone;

    @NotNull(message = "成交时间不能为空")
    private LocalDateTime dealTime;

    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    @NotNull(message = "实付金额不能为空")
    private BigDecimal actualAmount;

    private String paymentMethod;

    private LocalDateTime payTime;

    private Integer customerSource;

    private String sourceChannel;

    private String cashierCode;

    private String cashierName;

    private String remark;

    private String batchNo;

    @NotEmpty(message = "订单品项不能为空")
    @Valid
    private List<OrderItemDTO> items;

    @Valid
    private List<OrderRoleDTO> roles;
}
