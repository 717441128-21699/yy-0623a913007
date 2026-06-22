package com.medicalaesthetic.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AuditRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String auditNo;

    private Integer bizType;

    private String bizTypeName;

    private String bizNo;

    private String orderCode;

    private Integer auditLevel;

    private String auditLevelName;

    private Integer auditStatus;

    private String auditStatusName;

    private String submitBy;

    private String submitByName;

    private LocalDateTime submitTime;

    private String auditorCode;

    private String auditorName;

    private LocalDateTime auditTime;

    private String auditOpinion;

    private List<String> auditAttachments;

    private String adjustDetail;

    private Long previousAuditId;

    private String remark;

    private LocalDateTime createTime;
}
