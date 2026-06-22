package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.domain.dto.SplitRuleDTO;
import com.medicalaesthetic.domain.entity.SplitRule;
import com.medicalaesthetic.domain.entity.SplitRuleHistory;
import com.medicalaesthetic.service.service.SplitRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/rule")
@RequiredArgsConstructor
@Tag(name = "拆单规则接口")
public class SplitRuleController {

    private final SplitRuleService splitRuleService;

    @PostMapping("/create")
    @Operation(summary = "创建规则")
    public Result<SplitRule> createRule(@RequestBody @Valid SplitRuleDTO dto) {
        SplitRule rule = splitRuleService.createRule(dto);
        return Result.success(rule);
    }

    @PostMapping("/update")
    @Operation(summary = "更新规则")
    public Result<SplitRule> updateRule(@RequestBody @Valid SplitRuleDTO dto) {
        SplitRule rule = splitRuleService.updateRule(dto);
        return Result.success(rule);
    }

    @GetMapping("/{ruleCode}")
    @Operation(summary = "查询规则详情")
    public Result<SplitRule> getRuleDetail(@PathVariable String ruleCode) {
        SplitRule rule = splitRuleService.getRuleByCode(ruleCode);
        return Result.success(rule);
    }

    @GetMapping("/list")
    @Operation(summary = "查询规则列表")
    public Result<List<SplitRule>> getRuleList(
            @RequestParam(required = false) String brandCode,
            @RequestParam(required = false) Integer status) {
        List<SplitRule> rules = splitRuleService.getAllRules(brandCode, status);
        return Result.success(rules);
    }

    @GetMapping("/{ruleCode}/history")
    @Operation(summary = "查询规则版本历史")
    public Result<List<SplitRuleHistory>> getRuleHistory(@PathVariable String ruleCode) {
        List<SplitRuleHistory> history = splitRuleService.getRuleHistory(ruleCode);
        return Result.success(history);
    }

    @PutMapping("/{ruleCode}/status")
    @Operation(summary = "更新规则状态")
    public Result<Void> updateRuleStatus(
            @PathVariable String ruleCode,
            @RequestParam Integer status,
            @RequestParam String operator) {
        splitRuleService.updateRuleStatus(ruleCode, status, operator);
        return Result.success();
    }
}
