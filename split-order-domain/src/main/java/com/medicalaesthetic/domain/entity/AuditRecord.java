package com.medicalaesthetic.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_audit_record")
public class AuditRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("audit_no")
    private String auditNo;

    @TableField("biz_type")
    private Integer bizType;

    @TableField("biz_no")
    private String bizNo;

    @TableField("order_code")
    private String orderCode;

    @TableField("audit_level")
    private Integer auditLevel;

    @TableField("audit_status")
    private Integer auditStatus;

    @TableField("submit_by")
    private String submitBy;

    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("auditor_code")
    private String auditorCode;

    @TableField("auditor_name")
    private String auditorName;

    @TableField("audit_time")
    private LocalDateTime auditTime;

    @TableField("audit_opinion")
    private String auditOpinion;

    @TableField("audit_attachments")
    private String auditAttachments;

    @TableField("adjust_detail")
    private String adjustDetail;

    @TableField("previous_audit_id")
    private Long previousAuditId;

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
