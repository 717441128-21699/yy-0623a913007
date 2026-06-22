package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ManualSplitDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderItemId;

    @NotBlank(message = "咨询师编码不能为空")
    private String consultantCode;

    @NotBlank(message = "咨询师姓名不能为空")
    private String consultantName;

    @NotNull(message = "咨询师类型不能为空")
    private Integer consultantType;

    @NotBlank(message = "门店编码不能为空")
    private String storeCode;

    @NotBlank(message = "门店名称不能为空")
    private String storeName;

    @NotNull(message = "归属类型不能为空")
    private Integer ownershipType;

    private String ruleCode;

    private String ruleName;

    @NotNull(message = "拆分比例不能为空")
    private BigDecimal splitRatio;

    @NotNull(message = "拆分金额不能为空")
    private BigDecimal splitAmount;

    @NotNull(message = "业绩金额不能为空")
    private BigDecimal performanceAmount;

    @NotNull(message = "计算基数不能为空")
    private BigDecimal baseAmount;

    private Integer isCrossStore;

    private String performanceStoreCode;

    private String performanceStoreName;

    private String remark;
}
