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
@TableName("t_order")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_code")
    private String orderCode;

    @TableField("original_order_code")
    private String originalOrderCode;

    @TableField("order_type")
    private Integer orderType;

    @TableField("order_status")
    private Integer orderStatus;

    @TableField("brand_code")
    private String brandCode;

    @TableField("brand_name")
    private String brandName;

    @TableField("store_code")
    private String storeCode;

    @TableField("store_name")
    private String storeName;

    @TableField("customer_code")
    private String customerCode;

    @TableField("customer_name")
    private String customerName;

    @TableField("customer_phone")
    private String customerPhone;

    @TableField("deal_time")
    private LocalDateTime dealTime;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("discount_amount")
    private BigDecimal discountAmount;

    @TableField("actual_amount")
    private BigDecimal actualAmount;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("pay_time")
    private LocalDateTime payTime;

    @TableField("customer_source")
    private Integer customerSource;

    @TableField("source_channel")
    private String sourceChannel;

    @TableField("is_first_deal")
    private Integer isFirstDeal;

    @TableField("is_cross_store")
    private Integer isCrossStore;

    @TableField("split_batch_no")
    private String splitBatchNo;

    @TableField("split_status")
    private Integer splitStatus;

    @TableField("sync_finance_status")
    private Integer syncFinanceStatus;

    @TableField("sync_finance_time")
    private LocalDateTime syncFinanceTime;

    @TableField("refund_time")
    private LocalDateTime refundTime;

    @TableField("remark")
    private String remark;

    @TableField("cashier_code")
    private String cashierCode;

    @TableField("cashier_name")
    private String cashierName;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
