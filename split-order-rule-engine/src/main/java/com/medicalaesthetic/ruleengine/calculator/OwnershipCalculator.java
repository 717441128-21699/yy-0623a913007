package com.medicalaesthetic.ruleengine.calculator;

import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.SplitResultDetail;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.ruleengine.context.SplitContext;

import java.math.BigDecimal;
import java.util.List;

public interface OwnershipCalculator {

    String getRuleType();

    Integer getOwnershipType();

    boolean isApplicable(SplitContext context, SplitRule rule, OrderItem orderItem);

    List<SplitResultDetail> calculate(SplitContext context, SplitRule rule, SplitRuleConfigDTO config, OrderItem orderItem);

    default SplitResultDetail buildResultDetail(SplitContext context,
                                                SplitRule rule,
                                                OrderItem orderItem,
                                                String consultantCode,
                                                String consultantName,
                                                Integer consultantType,
                                                String storeCode,
                                                String storeName,
                                                BigDecimal splitRatio,
                                                BigDecimal splitAmount,
                                                BigDecimal performanceAmount,
                                                BigDecimal baseAmount,
                                                Integer isCrossStore,
                                                String performanceStoreCode,
                                                String performanceStoreName,
                                                int sortOrder) {
        SplitResultDetail detail = new SplitResultDetail();
        detail.setOrderCode(context.getOrder().getOrderCode());
        detail.setOrderItemId(orderItem != null ? orderItem.getId() : null);
        detail.setConsultantCode(consultantCode);
        detail.setConsultantName(consultantName);
        detail.setConsultantType(consultantType);
        detail.setStoreCode(storeCode);
        detail.setStoreName(storeName);
        detail.setOwnershipType(getOwnershipType());
        detail.setRuleCode(rule != null ? rule.getRuleCode() : null);
        detail.setRuleName(rule != null ? rule.getRuleName() : null);
        detail.setSplitRatio(splitRatio);
        detail.setSplitAmount(splitAmount);
        detail.setPerformanceAmount(performanceAmount);
        detail.setBaseAmount(baseAmount);
        detail.setIsCrossStore(isCrossStore != null ? isCrossStore : 0);
        detail.setPerformanceStoreCode(performanceStoreCode);
        detail.setPerformanceStoreName(performanceStoreName);
        detail.setSortOrder(sortOrder);
        return detail;
    }

    default BigDecimal calculateTieredRatio(SplitRuleConfigDTO config, BigDecimal amount) {
        if (!Boolean.TRUE.equals(config.getEnableTieredRatio())
                || config.getTieredRatios() == null
                || config.getTieredRatios().isEmpty()) {
            return config.getDefaultSplitRatio();
        }
        return config.getTieredRatios().stream()
                .filter(tier -> {
                    BigDecimal min = tier.getMinAmount() != null ? tier.getMinAmount() : BigDecimal.ZERO;
                    BigDecimal max = tier.getMaxAmount();
                    boolean ge = amount.compareTo(min) >= 0;
                    boolean lt = max == null || amount.compareTo(max) < 0;
                    return ge && lt;
                })
                .findFirst()
                .map(tier -> tier.getSplitRatio() != null ? tier.getSplitRatio() : config.getDefaultSplitRatio())
                .orElse(config.getDefaultSplitRatio() != null ? config.getDefaultSplitRatio() : BigDecimal.ZERO);
    }

    default BigDecimal calculateItemTypeWeight(SplitRuleConfigDTO config, String itemType) {
        if (!Boolean.TRUE.equals(config.getEnableItemTypeWeight())
                || config.getItemTypeWeights() == null
                || itemType == null) {
            return BigDecimal.ONE;
        }
        return config.getItemTypeWeights().stream()
                .filter(w -> itemType.equals(w.getItemType()))
                .findFirst()
                .map(w -> w.getWeightRatio() != null ? w.getWeightRatio() : BigDecimal.ONE)
                .orElse(BigDecimal.ONE);
    }
}
