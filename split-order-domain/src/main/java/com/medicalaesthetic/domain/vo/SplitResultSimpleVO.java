package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SplitResultSimpleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String splitNo;

    private String orderCode;

    private Integer processStatus;

    private String processStatusName;

    private BigDecimal totalSplitAmount;

    private LocalDateTime calcTime;

    private List<SplitResultDetailVO> details;
}
