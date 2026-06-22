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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_customer")
public class Customer implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("customer_code")
    private String customerCode;

    @TableField("customer_name")
    private String customerName;

    @TableField("phone")
    private String phone;

    @TableField("id_card_no")
    private String idCardNo;

    @TableField("gender")
    private Integer gender;

    @TableField("birthday")
    private LocalDate birthday;

    @TableField("customer_source")
    private Integer customerSource;

    @TableField("source_channel")
    private String sourceChannel;

    @TableField("first_consultant_code")
    private String firstConsultantCode;

    @TableField("first_consult_time")
    private LocalDateTime firstConsultTime;

    @TableField("first_deal_store_code")
    private String firstDealStoreCode;

    @TableField("first_deal_time")
    private LocalDateTime firstDealTime;

    @TableField("member_level")
    private String memberLevel;

    @TableField("total_consume_amount")
    private BigDecimal totalConsumeAmount;

    @TableField("total_deal_count")
    private Integer totalDealCount;

    @TableField("status")
    private Integer status;

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
