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
@TableName("t_finance_sync")
public class FinanceSync implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("sync_no")
    private String syncNo;

    @TableField("split_no")
    private String splitNo;

    @TableField("order_code")
    private String orderCode;

    @TableField("finance_voucher_no")
    private String financeVoucherNo;

    @TableField("sync_type")
    private Integer syncType;

    @TableField("sync_status")
    private Integer syncStatus;

    @TableField("sync_time")
    private LocalDateTime syncTime;

    @TableField("sync_content")
    private String syncContent;

    @TableField("finance_response")
    private String financeResponse;

    @TableField("retry_count")
    private Integer retryCount;

    @TableField("last_retry_time")
    private LocalDateTime lastRetryTime;

    @TableField("error_msg")
    private String errorMsg;

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
