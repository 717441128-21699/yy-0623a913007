package com.medicalaesthetic.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SplitRuleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "规则编码不能为空")
    private String ruleCode;

    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    @NotBlank(message = "规则类型不能为空")
    private String ruleType;

    private Integer rulePriority;

    @NotBlank(message = "品牌编码不能为空")
    private String brandCode;

    @NotBlank(message = "品牌名称不能为空")
    private String brandName;

    private List<String> applicableStores;

    private List<String> applicableItemTypes;

    @NotNull(message = "生效开始时间不能为空")
    private LocalDateTime effectiveStartTime;

    private LocalDateTime effectiveEndTime;

    private Integer ruleStatus;

    @Valid
    @NotNull(message = "规则配置不能为空")
    private SplitRuleConfigDTO ruleConfig;

    private String description;

    private String versionRemark;

    @NotBlank(message = "操作人不能为空")
    private String operator;
}
