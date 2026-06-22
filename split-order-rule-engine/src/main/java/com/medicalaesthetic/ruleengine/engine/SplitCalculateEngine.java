package com.medicalaesthetic.ruleengine.engine;

import com.medicalaesthetic.common.enums.OrderTypeEnum;
import com.medicalaesthetic.common.enums.SplitStatusEnum;
import com.medicalaesthetic.domain.dto.SplitRuleConfigDTO;
import com.medicalaesthetic.domain.entity.*;
import com.medicalaesthetic.infrastructure.repository.CustomerRepository;
import com.medicalaesthetic.infrastructure.repository.OrderRepository;
import com.medicalaesthetic.infrastructure.repository.SplitResultRepository;
import com.medicalaesthetic.infrastructure.repository.SplitRuleRepository;
import com.medicalaesthetic.ruleengine.calculator.OwnershipCalculator;
import com.medicalaesthetic.ruleengine.context.AbnormalInfo;
import com.medicalaesthetic.ruleengine.context.SplitContext;
import com.medicalaesthetic.ruleengine.matcher.RuleMatcher;
import com.medicalaesthetic.ruleengine.parser.RuleConfigParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SplitCalculateEngine {

    private final SplitRuleRepository splitRuleRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final SplitResultRepository splitResultRepository;

    private final List<OwnershipCalculator> calculators;
    private final RuleMatcher ruleMatcher;
    private final RuleConfigParser ruleConfigParser;

    public SplitContext execute(String orderCode, String splitBatchNo, String traceId) {
        log.info("开始执行拆单计算, orderCode:{}, batchNo:{}, traceId:{}", orderCode, splitBatchNo, traceId);

        Optional<Order> orderOpt = orderRepository.findByOrderCode(orderCode);
        if (orderOpt.isEmpty()) {
            throw new IllegalArgumentException("订单不存在: " + orderCode);
        }
        Order order = orderOpt.get();

        SplitContext context = buildContext(order, splitBatchNo, traceId);

        try {
            validateOrder(context);
            List<SplitRule> allRules = loadActiveRules(context);
            context.setMatchedRules(ruleMatcher.matchRules(context, allRules));
            loadRuleConfigs(context);
            executeCalculation(context);
            verifyAmount(context);
            processRefundOrModify(context);
            buildFinalResult(context);

            log.info("拆单计算完成, orderCode:{}, 明细数:{}, 是否人工处理:{}",
                    orderCode,
                    context.getResultDetails() != null ? context.getResultDetails().size() : 0,
                    context.isManualProcess());

        } catch (Exception e) {
            log.error("拆单计算异常, orderCode:{}, error:{}", orderCode, e.getMessage(), e);
            context.addAbnormal("SYS_001", "规则引擎异常",
                    "拆单规则计算引擎发生异常: " + e.getMessage(), 3);
            context.setManualProcess(true);
        }

        return context;
    }

    private SplitContext buildContext(Order order, String splitBatchNo, String traceId) {
        List<OrderItem> orderItems = orderRepository.findItemsByOrderCode(order.getOrderCode());
        List<OrderRole> orderRoles = orderRepository.findRolesByOrderCode(order.getOrderCode());

        Customer customer = null;
        List<CustomerOwnership> ownerships = new ArrayList<>();
        if (order.getCustomerCode() != null && !order.getCustomerCode().isEmpty()) {
            Optional<Customer> customerOpt = customerRepository.findByCustomerCode(order.getCustomerCode());
            if (customerOpt.isPresent()) {
                customer = customerOpt.get();
                ownerships = customerRepository.findActiveOwnerships(
                        customer.getCustomerCode(), order.getDealTime() != null ? order.getDealTime() : LocalDateTime.now());
            }
        }

        return SplitContext.builder()
                .traceId(traceId)
                .splitBatchNo(splitBatchNo)
                .order(order)
                .orderItems(orderItems)
                .orderRoles(orderRoles)
                .customer(customer)
                .customerOwnerships(ownerships)
                .abnormalInfos(new ArrayList<>())
                .hitRuleCodes(new ArrayList<>())
                .resultDetails(new ArrayList<>())
                .calcTime(LocalDateTime.now())
                .calcBy("SYSTEM")
                .build();
    }

    private void validateOrder(SplitContext context) {
        Order order = context.getOrder();

        if (order.getCustomerSource() == null && context.getCustomer() != null) {
            order.setCustomerSource(context.getCustomer().getCustomerSource());
        }

        if (order.getCustomerSource() == null) {
            context.addAbnormal("DATA_001", "顾客来源缺失",
                    "订单缺少顾客来源信息，无法确定首咨归属口径", 2);
        }

        if (order.getCustomerCode() == null || order.getCustomerCode().isEmpty()) {
            context.addAbnormal("DATA_002", "顾客信息缺失",
                    "订单缺少顾客编码信息", 2);
        }

        Set<Integer> requiredRoles = new HashSet<>(Arrays.asList(1, 3));
        Set<Integer> orderRoleTypes = context.getOrderRoles().stream()
                .map(OrderRole::getRoleType)
                .collect(Collectors.toSet());
        Set<Integer> ownershipTypes = context.getCustomerOwnerships().stream()
                .map(CustomerOwnership::getOwnershipType)
                .collect(Collectors.toSet());

        boolean hasFirstConsult = orderRoleTypes.contains(1) || ownershipTypes.contains(1)
                || (context.getCustomer() != null && context.getCustomer().getFirstConsultantCode() != null);
        boolean hasOnsite = orderRoleTypes.contains(3) || ownershipTypes.contains(3);

        if (!hasFirstConsult && !hasOnsite) {
            context.addAbnormal("DATA_003", "订单角色信息缺失",
                    "订单缺少必要的角色关联信息（首咨/现场面诊）", 2);
        }
    }

    private List<SplitRule> loadActiveRules(SplitContext context) {
        LocalDateTime effectiveTime = context.getOrder().getDealTime() != null
                ? context.getOrder().getDealTime() : LocalDateTime.now();
        return splitRuleRepository.findActiveRules(
                context.getOrder().getBrandCode(), effectiveTime);
    }

    private void loadRuleConfigs(SplitContext context) {
        Map<String, SplitRuleConfigDTO> configMap = new HashMap<>();
        if (context.getMatchedRules() != null) {
            for (SplitRule rule : context.getMatchedRules()) {
                SplitRuleConfigDTO config = ruleConfigParser.parseRuleConfig(rule);
                configMap.put(rule.getRuleCode(), config);
            }
        }
        context.setRuleConfigMap(configMap);
    }

    private void executeCalculation(SplitContext context) {
        if (context.getMatchedRules() == null || context.getMatchedRules().isEmpty()) {
            return;
        }

        List<OrderItem> orderItems = context.getOrderItems();
        if (orderItems == null || orderItems.isEmpty()) {
            calculateForOrder(context, null);
            return;
        }

        for (OrderItem orderItem : orderItems) {
            calculateForOrder(context, orderItem);
        }

        consolidateResultDetails(context);
    }

    private void calculateForOrder(SplitContext context, OrderItem orderItem) {
        Map<String, OwnershipCalculator> calculatorMap = calculators.stream()
                .collect(Collectors.toMap(OwnershipCalculator::getRuleType, c -> c));

        List<SplitRule> itemRules = orderItem != null
                ? ruleMatcher.matchRulesForItem(context, orderItem, context.getMatchedRules())
                : context.getMatchedRules();

        for (SplitRule rule : itemRules) {
            OwnershipCalculator calculator = calculatorMap.get(rule.getRuleType());
            if (calculator == null) {
                log.warn("未找到规则类型对应的计算器: {}", rule.getRuleType());
                continue;
            }

            if (!calculator.isApplicable(context, rule, orderItem)) {
                continue;
            }

            SplitRuleConfigDTO config = context.getRuleConfigMap().get(rule.getRuleCode());
            if (config == null) {
                config = new SplitRuleConfigDTO();
            }

            List<SplitResultDetail> details = calculator.calculate(context, rule, config, orderItem);
            if (details != null && !details.isEmpty()) {
                details.forEach(context::addResultDetail);
            }
        }
    }

    private void consolidateResultDetails(SplitContext context) {
        if (context.getResultDetails() == null || context.getResultDetails().isEmpty()) {
            return;
        }

        Map<String, SplitResultDetail> mergedMap = new LinkedHashMap<>();

        for (SplitResultDetail detail : context.getResultDetails()) {
            String key = (detail.getOrderItemId() != null ? detail.getOrderItemId() : "ALL")
                    + "_" + detail.getConsultantCode()
                    + "_" + detail.getOwnershipType();

            if (mergedMap.containsKey(key)) {
                SplitResultDetail existing = mergedMap.get(key);
                existing.setSplitAmount(existing.getSplitAmount().add(detail.getSplitAmount()));
                existing.setPerformanceAmount(existing.getPerformanceAmount().add(detail.getPerformanceAmount()));
                existing.setBaseAmount(existing.getBaseAmount().add(detail.getBaseAmount()));
                if (existing.getBaseAmount().compareTo(BigDecimal.ZERO) > 0) {
                    existing.setSplitRatio(existing.getSplitAmount()
                            .divide(existing.getBaseAmount(), 4, RoundingMode.HALF_UP));
                }
            } else {
                mergedMap.put(key, detail);
            }
        }

        List<SplitResultDetail> sorted = new ArrayList<>(mergedMap.values());
        sorted.sort(Comparator.comparing(SplitResultDetail::getSortOrder,
                Comparator.nullsLast(Comparator.naturalOrder())));
        context.setResultDetails(sorted);
    }

    private void verifyAmount(SplitContext context) {
        if (context.getResultDetails() == null || context.getResultDetails().isEmpty()) {
            return;
        }

        Map<Long, BigDecimal> itemSplitAmounts = new HashMap<>();
        BigDecimal totalSplitAmount = BigDecimal.ZERO;

        for (SplitResultDetail detail : context.getResultDetails()) {
            Long itemId = detail.getOrderItemId() != null ? detail.getOrderItemId() : 0L;
            itemSplitAmounts.merge(itemId, detail.getSplitAmount(), BigDecimal::add);
            totalSplitAmount = totalSplitAmount.add(detail.getSplitAmount());
        }

        BigDecimal orderActualAmount = context.getOrder().getActualAmount() != null
                ? context.getOrder().getActualAmount() : BigDecimal.ZERO;

        if (totalSplitAmount.compareTo(BigDecimal.ZERO) == 0) {
            context.addAbnormal("AMOUNT_001", "拆单金额不匹配",
                    "拆分总金额为0，请检查规则配置或人工处理", 2);
            return;
        }

        BigDecimal diff = totalSplitAmount.subtract(orderActualAmount).abs();
        if (diff.compareTo(new BigDecimal("0.02")) > 0) {
            context.addAbnormal("AMOUNT_001", "拆单金额不匹配",
                    "拆分明细金额汇总(" + totalSplitAmount + ")与订单实付金额("
                            + orderActualAmount + ")不一致，差额:" + diff, 2);
        }

        context.setTotalSplitAmount(totalSplitAmount);
    }

    private void processRefundOrModify(SplitContext context) {
        Integer orderType = context.getOrder().getOrderType();
        if (orderType == null) {
            return;
        }

        if (OrderTypeEnum.REFUND.getCode().equals(orderType)
                || OrderTypeEnum.MODIFY.getCode().equals(orderType)
                || OrderTypeEnum.SUPPLEMENT.getCode().equals(orderType)) {

            String originalOrderCode = context.getOrder().getOriginalOrderCode();
            if (originalOrderCode != null && !originalOrderCode.isEmpty()) {
                log.info("退单/改单/补款处理, orderCode:{}, originalOrderCode:{}",
                        context.getOrder().getOrderCode(), originalOrderCode);
                context.getResultDetails().forEach(detail -> {
                    if (OrderTypeEnum.REFUND.getCode().equals(orderType)) {
                        detail.setSplitAmount(detail.getSplitAmount().negate());
                        detail.setPerformanceAmount(detail.getPerformanceAmount().negate());
                        detail.setBaseAmount(detail.getBaseAmount().negate());
                    }
                });
            }
        }
    }

    private void buildFinalResult(SplitContext context) {
        if (context.getResultDetails() == null || context.getResultDetails().isEmpty()) {
            if (!context.hasAbnormal()) {
                context.addAbnormal("RULE_002", "未匹配到规则",
                        "拆单计算未产生任何明细，请检查规则配置", 2);
            }
        }

        if (context.needManualProcess()) {
            context.setManualProcess(true);
            log.info("订单[{}]需要人工处理, 异常数:{}",
                    context.getOrder().getOrderCode(),
                    context.getAbnormalInfos() != null ? context.getAbnormalInfos().size() : 0);
            if (context.getAbnormalInfos() != null) {
                for (AbnormalInfo info : context.getAbnormalInfos()) {
                    log.info("  异常: {} - {} - {}", info.getAbnormalCode(),
                            info.getAbnormalName(), info.getAbnormalReason());
                }
            }
        }
    }

    public SplitResult buildSplitResultEntity(SplitContext context) {
        SplitResult result = new SplitResult();
        result.setOrderCode(context.getOrder().getOrderCode());
        result.setSplitBatchNo(context.getSplitBatchNo());
        result.setCalcVersion(getNextCalcVersion(context.getOrder().getOrderCode()));
        result.setIsManualProcess(context.isManualProcess() ? 1 : 0);
        result.setProcessStatus(context.isManualProcess() ? 3 : 0);
        result.setTotalSplitAmount(context.getTotalSplitAmount());
        result.setVerifyAmount(context.getOrder().getActualAmount());
        result.setIsAmountMatch(!context.hasAbnormal()
                || context.getAbnormalInfos().stream()
                .noneMatch(a -> "AMOUNT_001".equals(a.getAbnormalCode())) ? 1 : 0);
        result.setAbnormalCodes(context.getAbnormalCodesStr());
        result.setAbnormalReasons(context.getAbnormalReasonsStr());
        result.setRuleCodes(context.getHitRuleCodes() != null
                ? String.join(",", context.getHitRuleCodes()) : "");
        result.setCalcTime(context.getCalcTime());
        result.setCalcBy(context.getCalcBy());
        return result;
    }

    private int getNextCalcVersion(String orderCode) {
        List<SplitResult> existing = splitResultRepository.findByOrderCode(orderCode);
        if (existing == null || existing.isEmpty()) {
            return 1;
        }
        return existing.stream()
                .mapToInt(SplitResult::getCalcVersion)
                .max()
                .orElse(0) + 1;
    }
}
