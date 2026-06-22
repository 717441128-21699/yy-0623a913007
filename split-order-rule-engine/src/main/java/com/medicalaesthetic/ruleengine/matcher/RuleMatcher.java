package com.medicalaesthetic.ruleengine.matcher;

import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.ruleengine.context.SplitContext;
import com.medicalaesthetic.ruleengine.parser.RuleConfigParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class RuleMatcher {

    private final RuleConfigParser ruleConfigParser;

    public List<SplitRule> matchRules(SplitContext context, List<SplitRule> allRules) {
        List<SplitRule> matchedRules = new ArrayList<>();
        if (allRules == null || allRules.isEmpty()) {
            context.addAbnormal("RULE_002", "未匹配到规则",
                    "当前订单未配置任何拆单规则", 2);
            return matchedRules;
        }

        for (SplitRule rule : allRules) {
            if (isRuleMatch(context, rule)) {
                matchedRules.add(rule);
                context.addHitRuleCode(rule.getRuleCode());
                log.debug("订单[{}]匹配到规则: {} - {}",
                        context.getOrder().getOrderCode(),
                        rule.getRuleCode(), rule.getRuleName());
            }
        }

        if (matchedRules.isEmpty()) {
            context.addAbnormal("RULE_002", "未匹配到规则",
                    "当前订单未匹配到任何适用的拆单规则，请配置相应规则或人工处理", 2);
        } else {
            checkRuleConflict(context, matchedRules);
            matchedRules = matchedRules.stream()
                    .sorted(Comparator.comparing(SplitRule::getRulePriority).reversed()
                            .thenComparing(SplitRule::getUpdateTime).reversed())
                    .collect(Collectors.toList());
        }

        return matchedRules;
    }

    public List<SplitRule> matchRulesForItem(SplitContext context, OrderItem orderItem,
                                             List<SplitRule> rules) {
        return rules.stream()
                .filter(rule -> ruleConfigParser.isItemTypeApplicable(rule, orderItem.getItemType()))
                .collect(Collectors.toList());
    }

    private boolean isRuleMatch(SplitContext context, SplitRule rule) {
        if (rule.getBrandCode() != null && !rule.getBrandCode().isEmpty()
                && !rule.getBrandCode().equals(context.getOrder().getBrandCode())) {
            return false;
        }
        if (!ruleConfigParser.isStoreApplicable(rule, context.getOrder().getStoreCode())) {
            return false;
        }
        return true;
    }

    private void checkRuleConflict(SplitContext context, List<SplitRule> matchedRules) {
        int maxPriority = matchedRules.stream()
                .mapToInt(SplitRule::getRulePriority)
                .max()
                .orElse(0);

        long samePriorityCount = matchedRules.stream()
                .filter(r -> r.getRulePriority() == maxPriority)
                .count();

        if (samePriorityCount > 1) {
            List<String> conflictRules = matchedRules.stream()
                    .filter(r -> r.getRulePriority() == maxPriority)
                    .map(SplitRule::getRuleCode)
                    .toList();
            context.addAbnormal("RULE_001", "规则匹配冲突",
                    "多条规则同时命中且优先级相同: " + String.join(",", conflictRules)
                            + "，请检查规则配置或调整规则优先级", 2);
            log.warn("订单[{}]规则冲突: {}", context.getOrder().getOrderCode(), conflictRules);
        }
    }
}
