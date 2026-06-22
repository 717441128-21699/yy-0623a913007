package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AppealVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String appealNo;

    private String splitNo;

    private String orderCode;

    private String appellantCode;

    private String appellantName;

    private Integer appellantType;

    private String appellantTypeName;

    private LocalDateTime appealTime;

    private Integer appealType;

    private String appealTypeName;

    private String appealReason;

    private List<String> appealAttachments;

    private String expectedResult;

    private Integer appealStatus;

    private String appealStatusName;

    private String handlerCode;

    private String handlerName;

    private LocalDateTime handleTime;

    private String handleOpinion;

    private Integer handleResult;

    private String handleResultName;

    private String adjustSplitNo;

    private BigDecimal adjustAmount;

    private String remark;

    private LocalDateTime createTime;

    private SplitResultSimpleVO splitResult;
}
