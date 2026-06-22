package com.medicalaesthetic.ruleengine.calculator;

import com.medicalaesthetic.common.enums.ConsultantTypeEnum;
import com.medicalaesthetic.common.enums.OwnershipTypeEnum;
import com.medicalaesthetic.common.enums.RuleTypeEnum;
import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.OrderRole;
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
import java.util.Map;

@Slf4j
@Component
public class NetworkInviteCalculator implements OwnershipCalculator {

    private static final int ROLE_TYPE_NETWORK = 2;

    @Override
    public String getRuleType() {
        return RuleTypeEnum.NETWORK_INVITE.getCode();
    }

    @Override
    public Integer getOwnershipType() {
        return OwnershipTypeEnum.NETWORK_INVITE.getCode();
    }

    @Override
    public boolean isApplicable(SplitContext context, SplitRule rule, OrderItem orderItem) {
        Map<Integer, OrderRole> roleMap = context.getRoleMap();
        if (roleMap.containsKey(ROLE_TYPE_NETWORK)) {
            return true;
        }
        List<com.medicalaesthetic.domain.entity.CustomerOwnership> ownerships =
                context.getOwnershipTypeMap().get(OwnershipTypeEnum.NETWORK_INVITE.getCode());
        return ownerships != null && !ownerships.isEmpty();
    }

    @Override
    public List<SplitResultDetail> calculate(SplitContext context, SplitRule rule,
                                             SplitRuleConfigDTO config, OrderItem orderItem) {
        OrderRole role = context.getRoleMap().get(ROLE_TYPE_NETWORK);
        String consultantCode;
        String consultantName;
        String storeCode = context.getOrder().getStoreCode();
        String storeName = context.getOrder().getStoreName();

        if (role != null) {
            consultantCode = role.getConsultantCode();
            consultantName = role.getConsultantName();
            if (role.getStoreCode() != null) {
                storeCode = role.getStoreCode();
            }
            if (role.getStoreName() != null) {
                storeName = role.getStoreName();
            }
        } else {
            List<com.medicalaesthetic.domain.entity.CustomerOwnership> ownerships =
                    context.getOwnershipTypeMap().get(OwnershipTypeEnum.NETWORK_INVITE.getCode());
            if (ownerships == null || ownerships.isEmpty()) {
                return Collections.emptyList();
            }
            if (ownerships.size() > 1) {
                context.addAbnormal("ROLE_002", "角色冲突-跨店同角色",
                        "网电邀约角色存在多门店归属记录，请人工确认", 2);
            }
            com.medicalaesthetic.domain.entity.CustomerOwnership ownership = ownerships.get(0);
            consultantCode = ownership.getConsultantCode();
            consultantName = ownership.getConsultantName();
            storeCode = ownership.getStoreCode();
            storeName = ownership.getStoreName();
        }

        BigDecimal baseAmount = orderItem != null ? orderItem.getActualAmount()
                : context.getOrder().getActualAmount();
        BigDecimal itemTypeWeight = calculateItemTypeWeight(config,
                orderItem != null ? orderItem.getItemType() : null);
        BigDecimal actualBaseAmount = baseAmount.multiply(itemTypeWeight)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal splitRatio = calculateTieredRatio(config, actualBaseAmount);
        if (splitRatio == null) {
            splitRatio = config.getDefaultSplitRatio() != null
                    ? config.getDefaultSplitRatio() : new BigDecimal("0.05");
        }

        if (role != null && role.getInvolvementDegree() != null && role.getInvolvementDegree() < 100) {
            BigDecimal involvement = BigDecimal.valueOf(role.getInvolvementDegree())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            splitRatio = splitRatio.multiply(involvement).setScale(4, RoundingMode.HALF_UP);
        }

        BigDecimal splitAmount = actualBaseAmount.multiply(splitRatio)
                .setScale(2, RoundingMode.HALF_UP);

        boolean isCrossStore = !storeCode.equals(context.getOrder().getStoreCode());
        BigDecimal performanceAmount = splitAmount;
        String performanceStoreCode = storeCode;
        String performanceStoreName = storeName;
        if (isCrossStore && config.getCrossStoreRatioAdjust() != null && config.getCrossStoreRatioAdjust() > 0) {
            BigDecimal adjustRatio = BigDecimal.valueOf(config.getCrossStoreRatioAdjust())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            performanceAmount = splitAmount.multiply(BigDecimal.ONE.subtract(adjustRatio))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        if (config.getFixedSplitAmount() != null && config.getFixedSplitAmount().compareTo(BigDecimal.ZERO) > 0) {
            splitAmount = config.getFixedSplitAmount();
            performanceAmount = splitAmount;
        }

        SplitResultDetail detail = buildResultDetail(
                context, rule, orderItem,
                consultantCode, consultantName,
                ConsultantTypeEnum.NETWORK.getCode(),
                storeCode, storeName,
                splitRatio, splitAmount, performanceAmount, actualBaseAmount,
                isCrossStore ? 1 : 0,
                performanceStoreCode, performanceStoreName,
                2
        );

        List<SplitResultDetail> result = new ArrayList<>();
        result.add(detail);
        return result;
    }
}
