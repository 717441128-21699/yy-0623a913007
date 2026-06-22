package com.medicalaesthetic.ruleengine.calculator;

import com.medicalaesthetic.common.enums.ConsultantTypeEnum;
import com.medicalaesthetic.common.enums.OwnershipTypeEnum;
import com.medicalaesthetic.common.enums.RuleTypeEnum;
import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.*;
import com.medicalaesthetic.ruleengine.context.SplitContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class FirstConsultCalculator implements OwnershipCalculator {

    @Override
    public String getRuleType() {
        return RuleTypeEnum.FIRST_CONSULT.getCode();
    }

    @Override
    public Integer getOwnershipType() {
        return OwnershipTypeEnum.FIRST_CONSULT.getCode();
    }

    @Override
    public boolean isApplicable(SplitContext context, SplitRule rule, OrderItem orderItem) {
        if (context.getCustomer() == null) {
            return false;
        }
        String firstConsultantCode = context.getCustomer().getFirstConsultantCode();
        if (firstConsultantCode == null || firstConsultantCode.isEmpty()) {
            List<CustomerOwnership> ownerships = context.getOwnershipTypeMap().get(OwnershipTypeEnum.FIRST_CONSULT.getCode());
            if (ownerships == null || ownerships.isEmpty()) {
                context.addAbnormal("DATA_002", "首咨咨询师缺失",
                        "未找到顾客[" + context.getCustomer().getCustomerCode() + "]的首咨咨询师信息", 2);
            }
            return false;
        }
        if (context.getCustomer().getCustomerSource() == null) {
            context.addAbnormal("DATA_001", "顾客来源缺失",
                    "订单缺少顾客来源信息，无法确定首咨归属口径", 2);
        }
        return true;
    }

    @Override
    public List<SplitResultDetail> calculate(SplitContext context, SplitRule rule,
                                             SplitRuleConfigDTO config, OrderItem orderItem) {
        String firstConsultantCode = context.getCustomer().getFirstConsultantCode();
        Customer firstConsultant = getFirstConsultantFromOwnership(context);
        if (firstConsultant == null) {
            return Collections.emptyList();
        }

        BigDecimal baseAmount = orderItem != null ? orderItem.getActualAmount()
                : context.getOrder().getActualAmount();
        BigDecimal itemTypeWeight = calculateItemTypeWeight(config,
                orderItem != null ? orderItem.getItemType() : null);
        BigDecimal actualBaseAmount = baseAmount.multiply(itemTypeWeight)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal splitRatio = getFirstConsultRatio(context, config, actualBaseAmount);
        BigDecimal splitAmount = actualBaseAmount.multiply(splitRatio)
                .setScale(2, RoundingMode.HALF_UP);

        if (config.getMinSplitAmount() != null && splitAmount.compareTo(config.getMinSplitAmount()) < 0) {
            splitAmount = BigDecimal.ZERO;
        }
        if (config.getMaxSplitAmount() != null && splitAmount.compareTo(config.getMaxSplitAmount()) > 0) {
            splitAmount = config.getMaxSplitAmount();
        }

        boolean isCrossStore = !firstConsultant.getStoreCode().equals(context.getOrder().getStoreCode());
        BigDecimal performanceAmount = splitAmount;
        String performanceStoreCode = firstConsultant.getStoreCode();
        String performanceStoreName = firstConsultant.getStoreName();
        if (isCrossStore && config.getCrossStoreRatioAdjust() != null && config.getCrossStoreRatioAdjust() > 0) {
            BigDecimal adjustRatio = BigDecimal.valueOf(config.getCrossStoreRatioAdjust())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            performanceAmount = splitAmount.multiply(BigDecimal.ONE.subtract(adjustRatio))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        SplitResultDetail detail = buildResultDetail(
                context, rule, orderItem,
                firstConsultant.getConsultantCode(),
                firstConsultant.getConsultantName(),
                ConsultantTypeEnum.FIRST_CONSULT.getCode(),
                firstConsultant.getStoreCode(),
                firstConsultant.getStoreName(),
                splitRatio,
                splitAmount,
                performanceAmount,
                actualBaseAmount,
                isCrossStore ? 1 : 0,
                performanceStoreCode,
                performanceStoreName,
                1
        );

        List<SplitResultDetail> result = new ArrayList<>();
        result.add(detail);
        return result;
    }

    private Customer getFirstConsultantFromOwnership(SplitContext context) {
        String firstConsultantCode = context.getCustomer().getFirstConsultantCode();
        String firstConsultantName = firstConsultantCode;

        List<CustomerOwnership> ownerships = context.getOwnershipTypeMap().get(OwnershipTypeEnum.FIRST_CONSULT.getCode());
        if (ownerships != null && !ownerships.isEmpty()) {
            if (ownerships.size() > 1) {
                context.addAbnormal("ROLE_001", "角色冲突-多首咨",
                        "检测到多个首咨咨询师存在归属关系，请人工确认", 2);
            }
            CustomerOwnership firstOwnership = ownerships.get(0);
            firstConsultantCode = firstOwnership.getConsultantCode();
            firstConsultantName = firstOwnership.getConsultantName();
        }

        Customer customer = new Customer();
        customer.setConsultantCode(firstConsultantCode);
        customer.setConsultantName(firstConsultantName);

        if (ownerships != null && !ownerships.isEmpty()) {
            CustomerOwnership ownership = ownerships.get(0);
            customer.setStoreCode(ownership.getStoreCode());
            customer.setStoreName(ownership.getStoreName());
        } else {
            customer.setStoreCode(context.getOrder().getStoreCode());
            customer.setStoreName(context.getOrder().getStoreName());
        }

        return customer;
    }

    private BigDecimal getFirstConsultRatio(SplitContext context, SplitRuleConfigDTO config, BigDecimal amount) {
        Integer protectDays = config.getFirstConsultProtectDays();
        Integer protectRatio = config.getFirstConsultProtectRatio();
        if (protectDays != null && protectDays > 0
                && context.getCustomer().getFirstConsultTime() != null
                && protectRatio != null) {
            long daysBetween = ChronoUnit.DAYS.between(
                    context.getCustomer().getFirstConsultTime(),
                    LocalDateTime.now()
            );
            if (daysBetween <= protectDays) {
                return BigDecimal.valueOf(protectRatio).divide(BigDecimal.valueOf(100),
                        4, RoundingMode.HALF_UP);
            }
        }
        return calculateTieredRatio(config, amount);
    }

    private static class Customer {
        private String consultantCode;
        private String consultantName;
        private String storeCode;
        private String storeName;

        public String getConsultantCode() { return consultantCode; }
        public void setConsultantCode(String consultantCode) { this.consultantCode = consultantCode; }
        public String getConsultantName() { return consultantName; }
        public void setConsultantName(String consultantName) { this.consultantName = consultantName; }
        public String getStoreCode() { return storeCode; }
        public void setStoreCode(String storeCode) { this.storeCode = storeCode; }
        public String getStoreName() { return storeName; }
        public void setStoreName(String storeName) { this.storeName = storeName; }
    }
}
