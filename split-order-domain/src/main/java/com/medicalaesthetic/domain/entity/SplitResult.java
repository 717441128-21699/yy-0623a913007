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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_split_result")
public class SplitResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("split_no")
    private String splitNo;

    @TableField("order_code")
    private String orderCode;

    @TableField("order_item_id")
    private Long orderItemId;

    @TableField("split_batch_no")
    private String splitBatchNo;

    @TableField("calc_version")
    private Integer calcVersion;

    @TableField("is_manual_process")
    private Integer isManualProcess;

    @TableField("process_status")
    private Integer processStatus;

    @TableField("audit_status")
    private Integer auditStatus;

    @TableField("total_split_amount")
    private BigDecimal totalSplitAmount;

    @TableField("verify_amount")
    private BigDecimal verifyAmount;

    @TableField("is_amount_match")
    private Integer isAmountMatch;

    @TableField("abnormal_codes")
    private String abnormalCodes;

    @TableField("abnormal_reasons")
    private String abnormalReasons;

    @TableField("rule_codes")
    private String ruleCodes;

    @TableField("remark")
    private String remark;

    @TableField("calc_time")
    private LocalDateTime calcTime;

    @TableField("calc_by")
    private String calcBy;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
