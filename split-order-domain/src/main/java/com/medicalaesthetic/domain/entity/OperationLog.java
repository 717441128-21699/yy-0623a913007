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
@TableName("t_operation_log")
public class OperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("log_no")
    private String logNo;

    @TableField("trace_id")
    private String traceId;

    @TableField("biz_type")
    private String bizType;

    @TableField("biz_no")
    private String bizNo;

    @TableField("operation_type")
    private String operationType;

    @TableField("operation_desc")
    private String operationDesc;

    @TableField("operator_code")
    private String operatorCode;

    @TableField("operator_name")
    private String operatorName;

    @TableField("operator_type")
    private Integer operatorType;

    @TableField("operator_ip")
    private String operatorIp;

    @TableField("before_data")
    private String beforeData;

    @TableField("after_data")
    private String afterData;

    @TableField("diff_data")
    private String diffData;

    @TableField("request_param")
    private String requestParam;

    @TableField("response_result")
    private String responseResult;

    @TableField("cost_time")
    private Long costTime;

    @TableField("success")
    private Integer success;

    @TableField("error_msg")
    private String errorMsg;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
