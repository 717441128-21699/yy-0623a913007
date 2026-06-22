package com.medicalaesthetic.domain.dto;

import com.medicalaesthetic.common.dto.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class AppealStatusQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    private String appealNo;

    private String splitNo;

    private String orderCode;

    private Integer appealType;

    private Integer appealStatus;

    private String appellantCode;

    private Integer appellantType;

    private LocalDateTime appealStartTime;

    private LocalDateTime appealEndTime;
}
