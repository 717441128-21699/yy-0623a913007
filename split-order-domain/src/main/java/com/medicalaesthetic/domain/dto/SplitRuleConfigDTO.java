package com.medicalaesthetic.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SplitRuleConfigDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal defaultSplitRatio;

    private String calcBasis;

    private Boolean enableTieredRatio;

    private List<TieredRatioDTO> tieredRatios;

    private Integer firstConsultProtectDays;

    private Integer firstConsultProtectRatio;

    private BigDecimal minSplitAmount;

    private BigDecimal maxSplitAmount;

    private Integer crossStoreRatioAdjust;

    private Integer repeatPurchaseRatio;

    private Boolean enableItemTypeWeight;

    private List<ItemTypeWeightDTO> itemTypeWeights;

    private Boolean enableAmountDeduct;

    private String deductRule;

    private BigDecimal fixedSplitAmount;

    private List<ConsultantTypeRatioDTO> consultantTypeRatios;

    private String matchCondition;

    private List<String> customerSources;

    private List<Integer> consultantTypes;

    private String remark;
}
