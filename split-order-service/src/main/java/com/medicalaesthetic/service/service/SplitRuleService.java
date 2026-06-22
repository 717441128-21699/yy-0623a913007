package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.constant.SplitConstants;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.SplitRuleDTO;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.domain.entity.SplitRuleHistory;
import com.medicalaesthetic.infrastructure.repository.SplitRuleRepository;
import com.medicalaesthetic.ruleengine.parser.RuleConfigParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SplitRuleService {

    private final SplitRuleRepository splitRuleRepository;
    private final RuleConfigParser ruleConfigParser;
    private final OperationLogService operationLogService;
    private final RedissonClient redissonClient;

    @Transactional(rollbackFor = Exception.class)
    public SplitRule createRule(SplitRuleDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        String lockKey = SplitConstants.LOCK_RULE_PREFIX + dto.getRuleCode();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            Optional<SplitRule> existingOpt = splitRuleRepository.findByRuleCode(dto.getRuleCode());
            if (existingOpt.isPresent()) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXIST, "规则编码已存在");
            }

            SplitRule rule = convertToRuleEntity(dto);
            rule.setVersion(1);
            rule.setRuleConfig(ruleConfigParser.serializeRuleConfig(dto.getRuleConfig()));
            rule.setApplicableStores(dto.getApplicableStores() != null
                    ? String.join(",", dto.getApplicableStores()) : null);
            rule.setApplicableItemTypes(dto.getApplicableItemTypes() != null
                    ? String.join(",", dto.getApplicableItemTypes()) : null);
            rule.setCreateBy(dto.getOperator());
            rule.setUpdateBy(dto.getOperator());

            SplitRuleHistory history = buildHistory(rule, dto.getOperator(), dto.getVersionRemark());
            splitRuleRepository.saveRuleWithHistory(rule, history);

            operationLogService.logOperation(traceId, "RULE", rule.getRuleCode(),
                    "CREATE", "创建拆单规则",
                    dto.getOperator(), dto.getOperator(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return rule;

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "RULE", dto.getRuleCode(),
                    "CREATE", "创建拆单规则失败",
                    dto.getOperator(), dto.getOperator(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public SplitRule updateRule(SplitRuleDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        String lockKey = SplitConstants.LOCK_RULE_PREFIX + dto.getRuleCode();
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            Optional<SplitRule> existingOpt = splitRuleRepository.findByRuleCode(dto.getRuleCode());
            if (existingOpt.isEmpty()) {
                throw new BusinessException(ResultCode.RULE_NOT_FOUND);
            }
            SplitRule existing = existingOpt.get();

            SplitRule rule = convertToRuleEntity(dto);
            rule.setId(existing.getId());
            rule.setVersion(existing.getVersion() + 1);
            rule.setRuleConfig(ruleConfigParser.serializeRuleConfig(dto.getRuleConfig()));
            rule.setApplicableStores(dto.getApplicableStores() != null
                    ? String.join(",", dto.getApplicableStores()) : null);
            rule.setApplicableItemTypes(dto.getApplicableItemTypes() != null
                    ? String.join(",", dto.getApplicableItemTypes()) : null);
            rule.setCreateBy(existing.getCreateBy());
            rule.setUpdateBy(dto.getOperator());

            SplitRuleHistory history = buildHistory(rule, dto.getOperator(), dto.getVersionRemark());
            splitRuleRepository.saveRuleWithHistory(rule, history);

            operationLogService.logOperation(traceId, "RULE", rule.getRuleCode(),
                    "UPDATE", "更新拆单规则,版本:" + rule.getVersion(),
                    dto.getOperator(), dto.getOperator(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return rule;

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "RULE", dto.getRuleCode(),
                    "UPDATE", "更新拆单规则失败",
                    dto.getOperator(), dto.getOperator(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public SplitRule getRuleByCode(String ruleCode) {
        return splitRuleRepository.findByRuleCode(ruleCode)
                .orElseThrow(() -> new BusinessException(ResultCode.RULE_NOT_FOUND));
    }

    public List<SplitRule> getAllRules(String brandCode, Integer status) {
        return splitRuleRepository.findAllRules(brandCode, status);
    }

    public List<SplitRuleHistory> getRuleHistory(String ruleCode) {
        return splitRuleRepository.findHistoryByRuleCode(ruleCode);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRuleStatus(String ruleCode, Integer status, String operator) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        splitRuleRepository.findByRuleCode(ruleCode)
                .orElseThrow(() -> new BusinessException(ResultCode.RULE_NOT_FOUND));

        splitRuleRepository.updateRuleStatus(ruleCode, status, operator);

        operationLogService.logOperation(traceId, "RULE", ruleCode,
                "UPDATE", "更新规则状态:" + (status == 1 ? "启用" : "停用"),
                operator, operator, 2,
                System.currentTimeMillis() - startTime, 1, null);
    }

    private SplitRule convertToRuleEntity(SplitRuleDTO dto) {
        return SplitRule.builder()
                .ruleCode(dto.getRuleCode())
                .ruleName(dto.getRuleName())
                .ruleType(dto.getRuleType())
                .rulePriority(dto.getRulePriority() != null ? dto.getRulePriority() : 0)
                .brandCode(dto.getBrandCode())
                .brandName(dto.getBrandName())
                .effectiveStartTime(dto.getEffectiveStartTime() != null
                        ? dto.getEffectiveStartTime() : LocalDateTime.now())
                .effectiveEndTime(dto.getEffectiveEndTime())
                .ruleStatus(dto.getRuleStatus() != null ? dto.getRuleStatus() : 1)
                .description(dto.getDescription())
                .build();
    }

    private SplitRuleHistory buildHistory(SplitRule rule, String operator, String remark) {
        return SplitRuleHistory.builder()
                .ruleCode(rule.getRuleCode())
                .version(rule.getVersion())
                .ruleName(rule.getRuleName())
                .ruleType(rule.getRuleType())
                .rulePriority(rule.getRulePriority())
                .ruleConfig(rule.getRuleConfig())
                .effectiveStartTime(rule.getEffectiveStartTime())
                .effectiveEndTime(rule.getEffectiveEndTime())
                .versionRemark(remark)
                .createBy(operator)
                .build();
    }
}
