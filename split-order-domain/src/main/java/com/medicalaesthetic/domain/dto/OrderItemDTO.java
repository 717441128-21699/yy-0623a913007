package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "品项编码不能为空")
    private String itemCode;

    @NotBlank(message = "品项名称不能为空")
    private String itemName;

    private String itemCategory;

    private String itemType;

    @NotNull(message = "品项数量不能为空")
    private Integer quantity;

    @NotNull(message = "品项单价不能为空")
    private BigDecimal unitPrice;

    @NotNull(message = "原价金额不能为空")
    private BigDecimal originalAmount;

    private BigDecimal discountAmount;

    @NotNull(message = "实付金额不能为空")
    private BigDecimal actualAmount;

    private BigDecimal cardDeductAmount;

    private String performDoctorCode;

    private String performDoctorName;

    private LocalDateTime appointTime;

    private String remark;
}
