package com.medicalaesthetic.ruleengine.context;

import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.*;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class SplitContext implements Serializable {

    private static final long serialVersionUID = 1L;

    private String traceId;

    private String splitBatchNo;

    private Order order;

    private List<OrderItem> orderItems;

    private List<OrderRole> orderRoles;

    private Customer customer;

    private List<CustomerOwnership> customerOwnerships;

    private List<SplitRule> matchedRules;

    private Map<String, SplitRuleConfigDTO> ruleConfigMap;

    private Map<Integer, OrderRole> roleMap;

    private Map<Integer, List<CustomerOwnership>> ownershipTypeMap;

    private List<AbnormalInfo> abnormalInfos;

    private List<String> hitRuleCodes;

    private List<SplitResultDetail> resultDetails;

    private BigDecimal totalSplitAmount;

    private boolean isManualProcess;

    private LocalDateTime calcTime;

    private String calcBy;

    public void addAbnormal(String code, String name, String reason, Integer level) {
        if (abnormalInfos == null) {
            abnormalInfos = new ArrayList<>();
        }
        abnormalInfos.add(AbnormalInfo.builder()
                .abnormalCode(code)
                .abnormalName(name)
                .abnormalReason(reason)
                .abnormalLevel(level)
                .build());
        if (level != null && level >= 2) {
            isManualProcess = true;
        }
    }

    public void addHitRuleCode(String ruleCode) {
        if (hitRuleCodes == null) {
            hitRuleCodes = new ArrayList<>();
        }
        if (!hitRuleCodes.contains(ruleCode)) {
            hitRuleCodes.add(ruleCode);
        }
    }

    public void addResultDetail(SplitResultDetail detail) {
        if (resultDetails == null) {
            resultDetails = new ArrayList<>();
        }
        resultDetails.add(detail);
    }

    public Map<Integer, OrderRole> getRoleMap() {
        if (roleMap == null) {
            roleMap = new HashMap<>();
            if (orderRoles != null) {
                for (OrderRole role : orderRoles) {
                    roleMap.put(role.getRoleType(), role);
                }
            }
        }
        return roleMap;
    }

    public Map<Integer, List<CustomerOwnership>> getOwnershipTypeMap() {
        if (ownershipTypeMap == null) {
            ownershipTypeMap = new HashMap<>();
            if (customerOwnerships != null) {
                for (CustomerOwnership ownership : customerOwnerships) {
                    ownershipTypeMap
                            .computeIfAbsent(ownership.getOwnershipType(), k -> new ArrayList<>())
                            .add(ownership);
                }
            }
        }
        return ownershipTypeMap;
    }

    public boolean hasAbnormal() {
        return abnormalInfos != null && !abnormalInfos.isEmpty();
    }

    public boolean needManualProcess() {
        if (abnormalInfos == null) {
            return false;
        }
        return abnormalInfos.stream().anyMatch(a -> a.getAbnormalLevel() != null && a.getAbnormalLevel() >= 2);
    }

    public String getAbnormalCodesStr() {
        if (abnormalInfos == null || abnormalInfos.isEmpty()) {
            return "";
        }
        return String.join(";", abnormalInfos.stream()
                .map(AbnormalInfo::getAbnormalCode)
                .toList());
    }

    public String getAbnormalReasonsStr() {
        if (abnormalInfos == null || abnormalInfos.isEmpty()) {
            return "";
        }
        return String.join(";", abnormalInfos.stream()
                .map(a -> a.getAbnormalCode() + ":" + a.getAbnormalReason())
                .toList());
    }

    public BigDecimal getTotalSplitAmount() {
        if (resultDetails == null || resultDetails.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return resultDetails.stream()
                .map(SplitResultDetail::getSplitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
