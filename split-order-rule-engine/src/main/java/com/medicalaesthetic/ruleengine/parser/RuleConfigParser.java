package com.medicalaesthetic.ruleengine.parser;

import com.alibaba.fastjson2.JSON;
import com.medicalaesthetic.common.constant.SplitConstants;
import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.SplitRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class RuleConfigParser {

    public SplitRuleConfigDTO parseRuleConfig(SplitRule rule) {
        if (rule == null || rule.getRuleConfig() == null || rule.getRuleConfig().isEmpty()) {
            return new SplitRuleConfigDTO();
        }
        try {
            return JSON.parseObject(rule.getRuleConfig(), SplitRuleConfigDTO.class);
        } catch (Exception e) {
            log.error("解析规则配置失败, ruleCode:{}, error:{}", rule.getRuleCode(), e.getMessage());
            return new SplitRuleConfigDTO();
        }
    }

    public String serializeRuleConfig(SplitRuleConfigDTO config) {
        if (config == null) {
            return "{}";
        }
        return JSON.toJSONString(config);
    }

    public boolean isStoreApplicable(SplitRule rule, String storeCode) {
        if (rule == null || storeCode == null) {
            return false;
        }
        String applicableStores = rule.getApplicableStores();
        if (applicableStores == null || applicableStores.isEmpty()) {
            return true;
        }
        List<String> stores = java.util.Arrays.asList(applicableStores.split(SplitConstants.STORE_SEPARATOR));
        return stores.contains(storeCode);
    }

    public boolean isItemTypeApplicable(SplitRule rule, String itemType) {
        if (rule == null || itemType == null) {
            return true;
        }
        String applicableTypes = rule.getApplicableItemTypes();
        if (applicableTypes == null || applicableTypes.isEmpty()) {
            return true;
        }
        List<String> types = java.util.Arrays.asList(applicableTypes.split(SplitConstants.ITEM_TYPE_SEPARATOR));
        return types.contains(itemType);
    }

    public List<String> parseApplicableStores(String applicableStores) {
        if (applicableStores == null || applicableStores.isEmpty()) {
            return Collections.emptyList();
        }
        return java.util.Arrays.asList(applicableStores.split(SplitConstants.STORE_SEPARATOR));
    }

    public List<String> parseApplicableItemTypes(String applicableItemTypes) {
        if (applicableItemTypes == null || applicableItemTypes.isEmpty()) {
            return Collections.emptyList();
        }
        return java.util.Arrays.asList(applicableItemTypes.split(SplitConstants.ITEM_TYPE_SEPARATOR));
    }
}
