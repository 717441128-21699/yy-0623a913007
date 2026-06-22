package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AppealSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "拆单流水号不能为空")
    private String splitNo;

    @NotBlank(message = "订单号不能为空")
    private String orderCode;

    @NotBlank(message = "申诉人编码不能为空")
    private String appellantCode;

    @NotBlank(message = "申诉人姓名不能为空")
    private String appellantName;

    @NotNull(message = "申诉人类型不能为空")
    private Integer appellantType;

    @NotNull(message = "申诉类型不能为空")
    private Integer appealType;

    @NotBlank(message = "申诉理由不能为空")
    private String appealReason;

    private List<String> appealAttachments;

    private String expectedResult;

    private List<AppealAdjustDTO> adjustments;

    private String remark;

    private LocalDateTime appealTime;
}
