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
public class ManualSplitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "订单号不能为空")
    private String orderCode;

    @NotBlank(message = "批次号不能为空")
    private String splitBatchNo;

    @NotEmpty(message = "拆分明细不能为空")
    @Valid
    private List<ManualSplitDetailDTO> details;

    private String remark;

    @NotBlank(message = "操作人编码不能为空")
    private String operatorCode;

    @NotBlank(message = "操作人姓名不能为空")
    private String operatorName;

    private LocalDateTime operationTime;

    public BigDecimal getTotalSplitAmount() {
        if (details == null || details.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return details.stream()
                .map(ManualSplitDetailDTO::getSplitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
