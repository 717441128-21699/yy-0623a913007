package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AppealProcessDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "申诉单号不能为空")
    private String appealNo;

    @NotNull(message = "处理结果不能为空")
    private Integer handleResult;

    private String handleOpinion;

    private Boolean needRecalculate;

    private Boolean needResplit;

    private String adjustSplitNo;

    private BigDecimal adjustAmount;

    @NotBlank(message = "处理人编码不能为空")
    private String handlerCode;

    @NotBlank(message = "处理人姓名不能为空")
    private String handlerName;

    private LocalDateTime handleTime;

    private String remark;
}
