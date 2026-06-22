package com.medicalaesthetic.ruleengine.calculator;

import com.medicalaesthetic.common.enums.ConsultantTypeEnum;
import com.medicalaesthetic.common.enums.OwnershipTypeEnum;
import com.medicalaesthetic.common.enums.RuleTypeEnum;
import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.CustomerOwnership;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.SplitResultDetail;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.ruleengine.context.SplitContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class CrossStoreRepeatCalculator implements OwnershipCalculator {

    @Override
    public String getRuleType() {
        return RuleTypeEnum.CROSS_STORE.getCode();
    }

    @Override
    public Integer getOwnershipType() {
        return OwnershipTypeEnum.CROSS_STORE_REPEAT.getCode();
    }

    @Override
    public boolean isApplicable(SplitContext context, SplitRule rule, OrderItem orderItem) {
        if (context.getOrder().getIsCrossStore() == null
                || context.getOrder().getIsCrossStore() != 1) {
            return false;
        }
        if (context.getOrder().getIsFirstDeal() != null && context.getOrder().getIsFirstDeal() == 1) {
            return false;
        }
        List<CustomerOwnership> ownerships =
                context.getOwnershipTypeMap().get(OwnershipTypeEnum.FIRST_CONSULT.getCode());
        return ownerships != null && ownerships.stream()
                .anyMatch(o -> !o.getStoreCode().equals(context.getOrder().getStoreCode()));
    }

    @Override
    public List<SplitResultDetail> calculate(SplitContext context, SplitRule rule,
                                             SplitRuleConfigDTO config, OrderItem orderItem) {
        List<CustomerOwnership> ownerships =
                context.getOwnershipTypeMap().get(OwnershipTypeEnum.FIRST_CONSULT.getCode());
        if (ownerships == null || ownerships.isEmpty()) {
            return Collections.emptyList();
        }

        String orderStoreCode = context.getOrder().getStoreCode();
        CustomerOwnership crossStoreOwnership = ownerships.stream()
                .filter(o -> !o.getStoreCode().equals(orderStoreCode))
                .findFirst()
                .orElse(null);

        if (crossStoreOwnership == null) {
            return Collections.emptyList();
        }

        BigDecimal baseAmount = orderItem != null ? orderItem.getActualAmount()
                : context.getOrder().getActualAmount();
        BigDecimal itemTypeWeight = calculateItemTypeWeight(config,
                orderItem != null ? orderItem.getItemType() : null);
        BigDecimal actualBaseAmount = baseAmount.multiply(itemTypeWeight)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal splitRatio;
        if (config.getRepeatPurchaseRatio() != null) {
            splitRatio = BigDecimal.valueOf(config.getRepeatPurchaseRatio())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        } else {
            splitRatio = calculateTieredRatio(config, actualBaseAmount);
            if (splitRatio == null) {
                splitRatio = config.getDefaultSplitRatio() != null
                        ? config.getDefaultSplitRatio() : new BigDecimal("0.10");
            }
        }

        BigDecimal repeatRatio = splitRatio;
        if (config.getRepeatPurchaseRatio() != null) {
            repeatRatio = BigDecimal.valueOf(config.getRepeatPurchaseRatio())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        }

        BigDecimal splitAmount = actualBaseAmount.multiply(repeatRatio)
                .setScale(2, RoundingMode.HALF_UP);

        if (config.getMinSplitAmount() != null && splitAmount.compareTo(config.getMinSplitAmount()) < 0) {
            splitAmount = BigDecimal.ZERO;
        }

        boolean isCrossStore = true;
        BigDecimal performanceAmount = splitAmount;
        if (config.getCrossStoreRatioAdjust() != null && config.getCrossStoreRatioAdjust() > 0) {
            BigDecimal adjustRatio = BigDecimal.valueOf(config.getCrossStoreRatioAdjust())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            performanceAmount = splitAmount.multiply(BigDecimal.ONE.subtract(adjustRatio))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        SplitResultDetail detail = buildResultDetail(
                context, rule, orderItem,
                crossStoreOwnership.getConsultantCode(),
                crossStoreOwnership.getConsultantName(),
                ConsultantTypeEnum.FIRST_CONSULT.getCode(),
                crossStoreOwnership.getStoreCode(),
                crossStoreOwnership.getStoreName(),
                repeatRatio, splitAmount, performanceAmount, actualBaseAmount,
                1,
                crossStoreOwnership.getStoreCode(),
                crossStoreOwnership.getStoreName(),
                5
        );

        List<SplitResultDetail> result = new ArrayList<>();
        result.add(detail);
        return result;
    }
}
