package com.medicalaesthetic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.domain.entity.SplitRuleHistory;
import com.medicalaesthetic.infrastructure.mapper.SplitRuleHistoryMapper;
import com.medicalaesthetic.infrastructure.mapper.SplitRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SplitRuleRepository {

    private final SplitRuleMapper splitRuleMapper;
    private final SplitRuleHistoryMapper splitRuleHistoryMapper;

    @Transactional(rollbackFor = Exception.class)
    public void saveRuleWithHistory(SplitRule rule, SplitRuleHistory history) {
        if (rule.getId() == null) {
            splitRuleMapper.insert(rule);
        } else {
            splitRuleMapper.updateById(rule);
        }
        if (history != null) {
            history.setRuleCode(rule.getRuleCode());
            history.setVersion(rule.getVersion());
            splitRuleHistoryMapper.insert(history);
        }
    }

    public Optional<SplitRule> findByRuleCode(String ruleCode) {
        SplitRule rule = splitRuleMapper.selectOne(
                new LambdaQueryWrapper<SplitRule>().eq(SplitRule::getRuleCode, ruleCode)
        );
        return Optional.ofNullable(rule);
    }

    public List<SplitRule> findActiveRules(String brandCode, LocalDateTime effectiveTime) {
        LambdaQueryWrapper<SplitRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SplitRule::getRuleStatus, 1)
                .eq(SplitRule::getBrandCode, brandCode)
                .le(SplitRule::getEffectiveStartTime, effectiveTime)
                .and(w -> w.isNull(SplitRule::getEffectiveEndTime)
                        .or().ge(SplitRule::getEffectiveEndTime, effectiveTime));
        wrapper.orderByDesc(SplitRule::getRulePriority, SplitRule::getUpdateTime);
        return splitRuleMapper.selectList(wrapper);
    }

    public List<SplitRule> findByTypeAndBrand(String ruleType, String brandCode, LocalDateTime effectiveTime) {
        LambdaQueryWrapper<SplitRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SplitRule::getRuleStatus, 1)
                .eq(SplitRule::getRuleType, ruleType)
                .eq(SplitRule::getBrandCode, brandCode)
                .le(SplitRule::getEffectiveStartTime, effectiveTime)
                .and(w -> w.isNull(SplitRule::getEffectiveEndTime)
                        .or().ge(SplitRule::getEffectiveEndTime, effectiveTime));
        wrapper.orderByDesc(SplitRule::getRulePriority, SplitRule::getUpdateTime);
        return splitRuleMapper.selectList(wrapper);
    }

    public List<SplitRuleHistory> findHistoryByRuleCode(String ruleCode) {
        return splitRuleHistoryMapper.selectList(
                new LambdaQueryWrapper<SplitRuleHistory>()
                        .eq(SplitRuleHistory::getRuleCode, ruleCode)
                        .orderByDesc(SplitRuleHistory::getVersion, SplitRuleHistory::getCreateTime)
        );
    }

    public Optional<SplitRuleHistory> findHistoryByVersion(String ruleCode, Integer version) {
        SplitRuleHistory history = splitRuleHistoryMapper.selectOne(
                new LambdaQueryWrapper<SplitRuleHistory>()
                        .eq(SplitRuleHistory::getRuleCode, ruleCode)
                        .eq(SplitRuleHistory::getVersion, version)
        );
        return Optional.ofNullable(history);
    }

    public void updateRuleStatus(String ruleCode, Integer status, String updateBy) {
        SplitRule rule = new SplitRule();
        rule.setRuleStatus(status);
        rule.setUpdateBy(updateBy);
        splitRuleMapper.update(rule,
                new LambdaQueryWrapper<SplitRule>().eq(SplitRule::getRuleCode, ruleCode));
    }

    public List<SplitRule> findAllRules(String brandCode, Integer status) {
        LambdaQueryWrapper<SplitRule> wrapper = new LambdaQueryWrapper<>();
        if (brandCode != null && !brandCode.isEmpty()) {
            wrapper.eq(SplitRule::getBrandCode, brandCode);
        }
        if (status != null) {
            wrapper.eq(SplitRule::getRuleStatus, status);
        }
        wrapper.orderByDesc(SplitRule::getRulePriority, SplitRule::getUpdateTime);
        return splitRuleMapper.selectList(wrapper);
    }
}
