package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BatchProcessVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String batchNo;

    private Integer batchType;

    private String batchTypeName;

    private String brandCode;

    private String brandName;

    private String storeCode;

    private String storeName;

    private LocalDate batchDate;

    private Integer totalCount;

    private Integer successCount;

    private Integer manualCount;

    private Integer failCount;

    private BigDecimal successRate;

    private String successRateText;

    private Map<String, Integer> abnormalStatistics;

    private List<AbnormalStatItemVO> abnormalItems;

    private Integer triggerType;

    private String triggerTypeName;

    private String triggerBy;

    private LocalDateTime processStartTime;

    private LocalDateTime processEndTime;

    private Long processCostTime;

    private Integer processStatus;

    private String processStatusName;

    private String remark;

    private LocalDateTime createTime;
}
