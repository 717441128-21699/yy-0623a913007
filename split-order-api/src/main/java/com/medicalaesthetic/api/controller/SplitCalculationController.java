package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.common.vo.PageResult;
import com.medicalaesthetic.domain.dto.ConsultantPerformanceQueryDTO;
import com.medicalaesthetic.domain.dto.ManualSplitDTO;
import com.medicalaesthetic.domain.dto.SplitResultQueryDTO;
import com.medicalaesthetic.domain.vo.BatchProcessVO;
import com.medicalaesthetic.domain.vo.ConsultantPerformanceVO;
import com.medicalaesthetic.domain.vo.SplitResultVO;
import com.medicalaesthetic.service.service.SplitCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/split")
@RequiredArgsConstructor
@Tag(name = "规则计算接口")
public class SplitCalculationController {

    private final SplitCalculationService splitCalculationService;

    @PostMapping("/calculate/{orderCode}")
    @Operation(summary = "单订单拆单计算")
    public Result<SplitResultVO> calculateSingleOrder(
            @PathVariable String orderCode,
            @RequestParam(required = false) String operatorCode,
            @RequestParam(required = false) String operatorName) {
        SplitResultVO result = splitCalculationService.calculateSingleOrder(orderCode, operatorCode, operatorName);
        return Result.success(result);
    }

    @PostMapping("/batch/calculate")
    @Operation(summary = "批量拆单计算")
    public Result<BatchProcessVO> batchCalculate(
            @RequestParam(required = false) String brandCode,
            @RequestParam(required = false) String storeCode,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(required = false) Integer batchType,
            @RequestParam(required = false) String operatorCode,
            @RequestParam(required = false) String operatorName) {
        BatchProcessVO result = splitCalculationService.batchCalculate(brandCode, storeCode, startTime, endTime, limit, batchType, operatorCode, operatorName);
        return Result.success(result);
    }

    @PostMapping("/manual")
    @Operation(summary = "人工拆单处理")
    public Result<SplitResultVO> processManualSplit(@RequestBody @Valid ManualSplitDTO dto) {
        SplitResultVO result = splitCalculationService.processManualSplit(dto);
        return Result.success(result);
    }

    @GetMapping("/result/{splitNo}")
    @Operation(summary = "查询拆单结果详情")
    public Result<SplitResultVO> getSplitResultDetail(@PathVariable String splitNo) {
        SplitResultVO result = splitCalculationService.getSplitResultDetail(splitNo);
        return Result.success(result);
    }

    @GetMapping("/result/order/{orderCode}")
    @Operation(summary = "查询订单拆单历史")
    public Result<List<SplitResultVO>> getSplitResultsByOrder(@PathVariable String orderCode) {
        List<SplitResultVO> results = splitCalculationService.getSplitResultsByOrder(orderCode);
        return Result.success(results);
    }

    @GetMapping("/result/page")
    @Operation(summary = "分页查询拆单结果")
    public Result<PageResult<SplitResultVO>> pageQuerySplitResult(@Valid SplitResultQueryDTO query) {
        PageResult<SplitResultVO> page = splitCalculationService.pageQuery(query);
        return Result.success(page);
    }

    @GetMapping("/consultant/performance")
    @Operation(summary = "查询咨询师业绩")
    public Result<PageResult<ConsultantPerformanceVO>> queryConsultantPerformance(@Valid ConsultantPerformanceQueryDTO query) {
        PageResult<ConsultantPerformanceVO> page = splitCalculationService.queryConsultantPerformance(query);
        return Result.success(page);
    }
}
