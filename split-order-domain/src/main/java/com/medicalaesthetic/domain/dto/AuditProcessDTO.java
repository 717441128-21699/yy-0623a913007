package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AuditProcessDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "审核流水号不能为空")
    private String auditNo;

    @NotNull(message = "审核结果不能为空")
    private Integer auditResult;

    private String auditOpinion;

    private List<String> auditAttachments;

    private List<AuditAdjustDTO> adjusts;

    private String adjustDetail;

    @NotBlank(message = "审核人编码不能为空")
    private String auditorCode;

    @NotBlank(message = "审核人姓名不能为空")
    private String auditorName;

    private LocalDateTime auditTime;

    private String remark;
}
