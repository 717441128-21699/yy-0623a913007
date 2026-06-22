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
@TableName("t_appeal")
public class Appeal implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("appeal_no")
    private String appealNo;

    @TableField("split_no")
    private String splitNo;

    @TableField("order_code")
    private String orderCode;

    @TableField("appellant_code")
    private String appellantCode;

    @TableField("appellant_name")
    private String appellantName;

    @TableField("appellant_type")
    private Integer appellantType;

    @TableField("appeal_time")
    private LocalDateTime appealTime;

    @TableField("appeal_type")
    private Integer appealType;

    @TableField("appeal_reason")
    private String appealReason;

    @TableField("appeal_attachments")
    private String appealAttachments;

    @TableField("expected_result")
    private String expectedResult;

    @TableField("appeal_status")
    private Integer appealStatus;

    @TableField("handler_code")
    private String handlerCode;

    @TableField("handler_name")
    private String handlerName;

    @TableField("handle_time")
    private LocalDateTime handleTime;

    @TableField("handle_opinion")
    private String handleOpinion;

    @TableField("handle_result")
    private Integer handleResult;

    @TableField("adjust_split_no")
    private String adjustSplitNo;

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
