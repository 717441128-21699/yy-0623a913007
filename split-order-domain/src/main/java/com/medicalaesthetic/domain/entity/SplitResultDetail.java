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
@TableName("t_split_result_detail")
public class SplitResultDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("split_no")
    private String splitNo;

    @TableField("order_code")
    private String orderCode;

    @TableField("order_item_id")
    private Long orderItemId;

    @TableField("consultant_code")
    private String consultantCode;

    @TableField("consultant_name")
    private String consultantName;

    @TableField("consultant_type")
    private Integer consultantType;

    @TableField("store_code")
    private String storeCode;

    @TableField("store_name")
    private String storeName;

    @TableField("ownership_type")
    private Integer ownershipType;

    @TableField("rule_code")
    private String ruleCode;

    @TableField("rule_name")
    private String ruleName;

    @TableField("split_ratio")
    private BigDecimal splitRatio;

    @TableField("split_amount")
    private BigDecimal splitAmount;

    @TableField("performance_amount")
    private BigDecimal performanceAmount;

    @TableField("base_amount")
    private BigDecimal baseAmount;

    @TableField("is_cross_store")
    private Integer isCrossStore;

    @TableField("performance_store_code")
    private String performanceStoreCode;

    @TableField("performance_store_name")
    private String performanceStoreName;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("remark")
    private String remark;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
