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
public class DoctorConvertCalculator implements OwnershipCalculator {

    private static final int ROLE_TYPE_DOCTOR_CONVERT = 4;
    private static final int ROLE_TYPE_PERFORM_DOCTOR = 5;

    @Override
    public String getRuleType() {
        return RuleTypeEnum.DOCTOR_CONVERT.getCode();
    }

    @Override
    public Integer getOwnershipType() {
        return OwnershipTypeEnum.DOCTOR_CONVERT.getCode();
    }

    @Override
    public boolean isApplicable(SplitContext context, SplitRule rule, OrderItem orderItem) {
        Map<Integer, OrderRole> roleMap = context.getRoleMap();
        if (roleMap.containsKey(ROLE_TYPE_DOCTOR_CONVERT)) {
            return true;
        }
        if (orderItem != null && orderItem.getPerformDoctorCode() != null
                && !orderItem.getPerformDoctorCode().isEmpty()) {
            return true;
        }
        if (roleMap.containsKey(ROLE_TYPE_PERFORM_DOCTOR)) {
            return true;
        }
        return false;
    }

    @Override
    public List<SplitResultDetail> calculate(SplitContext context, SplitRule rule,
                                             SplitRuleConfigDTO config, OrderItem orderItem) {
        OrderRole convertRole = context.getRoleMap().get(ROLE_TYPE_DOCTOR_CONVERT);
        String consultantCode;
        String consultantName;
        String storeCode = context.getOrder().getStoreCode();
        String storeName = context.getOrder().getStoreName();

        if (convertRole != null) {
            consultantCode = convertRole.getConsultantCode();
            consultantName = convertRole.getConsultantName();
            if (convertRole.getStoreCode() != null) {
                storeCode = convertRole.getStoreCode();
            }
            if (convertRole.getStoreName() != null) {
                storeName = convertRole.getStoreName();
            }
        } else if (orderItem != null && orderItem.getPerformDoctorCode() != null
                && !orderItem.getPerformDoctorCode().isEmpty()) {
            consultantCode = orderItem.getPerformDoctorCode();
            consultantName = orderItem.getPerformDoctorName() != null
                    ? orderItem.getPerformDoctorName() : consultantCode;
        } else {
            OrderRole performRole = context.getRoleMap().get(ROLE_TYPE_PERFORM_DOCTOR);
            if (performRole == null) {
                return Collections.emptyList();
            }
            consultantCode = performRole.getConsultantCode();
            consultantName = performRole.getConsultantName();
            if (performRole.getStoreCode() != null) {
                storeCode = performRole.getStoreCode();
            }
            if (performRole.getStoreName() != null) {
                storeName = performRole.getStoreName();
            }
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
                    ? config.getDefaultSplitRatio() : new BigDecimal("0.15");
        }

        if (convertRole != null && convertRole.getInvolvementDegree() != null
                && convertRole.getInvolvementDegree() < 100) {
            BigDecimal involvement = BigDecimal.valueOf(convertRole.getInvolvementDegree())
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
                ConsultantTypeEnum.DOCTOR.getCode(),
                storeCode, storeName,
                splitRatio, splitAmount, performanceAmount, actualBaseAmount,
                isCrossStore ? 1 : 0,
                performanceStoreCode, performanceStoreName,
                4
        );

        List<SplitResultDetail> result = new ArrayList<>();
        result.add(detail);
        return result;
    }
}
