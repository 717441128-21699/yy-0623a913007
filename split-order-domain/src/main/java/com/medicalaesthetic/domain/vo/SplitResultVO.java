package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SplitResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String splitNo;

    private String orderCode;

    private Long orderItemId;

    private String splitBatchNo;

    private Integer calcVersion;

    private Integer isManualProcess;

    private Integer processStatus;

    private String processStatusName;

    private Integer auditStatus;

    private String auditStatusName;

    private BigDecimal totalSplitAmount;

    private BigDecimal verifyAmount;

    private Integer isAmountMatch;

    private String abnormalCodes;

    private String abnormalReasons;

    private String ruleCodes;

    private String remark;

    private LocalDateTime calcTime;

    private String calcBy;

    private LocalDateTime createTime;

    private List<SplitResultDetailVO> details;

    private OrderSimpleVO orderInfo;
}
