package com.medicalaesthetic.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AuditSubmitDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @NotBlank(message = "业务单号不能为空")
    private String bizNo;

    @NotNull(message = "审核级别不能为空")
    private Integer auditLevel;

    private List<AuditAdjustDTO> adjusts;

    private String adjustDetail;

    @NotBlank(message = "提交人编码不能为空")
    private String submitBy;

    private String remark;

    private LocalDateTime submitTime;
}
