package com.medicalaesthetic.api.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.medicalaesthetic.common.enums.BatchTypeEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.vo.PageResult;
import com.medicalaesthetic.domain.dto.BatchProcessQueryDTO;
import com.medicalaesthetic.domain.entity.BatchProcess;
import com.medicalaesthetic.domain.vo.AbnormalStatItemVO;
import com.medicalaesthetic.domain.vo.BatchProcessVO;
import com.medicalaesthetic.infrastructure.repository.CommonRepository;
import com.medicalaesthetic.service.service.SplitCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/batch")
@RequiredArgsConstructor
@Tag(name = "批次处理接口")
public class BatchProcessController {

    private final SplitCalculationService splitCalculationService;
    private final CommonRepository commonRepository;

    @GetMapping("/{batchNo}")
    @Operation(summary = "查询批次详情")
    public Result<BatchProcessVO> getBatchDetail(@PathVariable String batchNo) {
        BatchProcess batch = commonRepository.findBatchByNo(batchNo)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "批次不存在"));
        Map<String, Integer> abnormalStats = parseAbnormalStatistics(batch.getAbnormalStatistics());
        BatchProcessVO vo = convertToBatchProcessVO(batch, abnormalStats);
        return Result.success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询批次列表")
    public Result<PageResult<BatchProcessVO>> pageQuery(@Valid BatchProcessQueryDTO query) {
        IPage<BatchProcess> page = commonRepository.pageBatchProcess(query);
        return PageResult.of(page, entity -> {
            Map<String, Integer> abnormalStats = parseAbnormalStatistics(entity.getAbnormalStatistics());
            return convertToBatchProcessVO(entity, abnormalStats);
        });
    }

    @GetMapping("/{batchNo}/abnormal")
    @Operation(summary = "查询批次异常统计")
    public Result<Map<String, Object>> getBatchAbnormal(@PathVariable String batchNo) {
        BatchProcess batch = commonRepository.findBatchByNo(batchNo)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "批次不存在"));
        Map<String, Integer> abnormalStats = parseAbnormalStatistics(batch.getAbnormalStatistics());

        Map<String, Object> result = new HashMap<>();
        result.put("batchNo", batch.getBatchNo());
        result.put("totalCount", batch.getTotalCount());
        result.put("successCount", batch.getSuccessCount());
        result.put("manualCount", batch.getManualCount());
        result.put("failCount", batch.getFailCount());
        result.put("abnormalStatistics", abnormalStats);

        List<AbnormalStatItemVO> abnormalItems = new ArrayList<>();
        if (abnormalStats != null && !abnormalStats.isEmpty()) {
            for (var entry : abnormalStats.entrySet()) {
                AbnormalStatItemVO item = new AbnormalStatItemVO();
                item.setAbnormalCode(entry.getKey());
                item.setCount(entry.getValue());
                commonRepository.findAbnormalByCode(entry.getKey()).ifPresent(abnormal -> {
                    item.setAbnormalName(abnormal.getAbnormalName());
                    item.setDescription(abnormal.getDescription());
                    item.setHandleSuggestion(abnormal.getHandleSuggestion());
                });
                abnormalItems.add(item);
            }
        }
        result.put("abnormalItems", abnormalItems);

        return Result.success(result);
    }

    private Map<String, Integer> parseAbnormalStatistics(String abnormalStatistics) {
        if (abnormalStatistics == null || abnormalStatistics.isEmpty()) {
            return null;
        }
        try {
            return com.alibaba.fastjson2.JSON.parseObject(abnormalStatistics,
                    new com.alibaba.fastjson2.TypeReference<Map<String, Integer>>() {});
        } catch (Exception e) {
            log.warn("解析异常统计数据失败: {}", abnormalStatistics, e);
            return null;
        }
    }

    private BatchProcessVO convertToBatchProcessVO(BatchProcess batch, Map<String, Integer> abnormalStats) {
        BatchProcessVO vo = new BatchProcessVO();
        vo.setId(batch.getId());
        vo.setBatchNo(batch.getBatchNo());
        vo.setBatchType(batch.getBatchType());
        vo.setBatchTypeName(BatchTypeEnum.getByCode(batch.getBatchType()) != null
                ? BatchTypeEnum.getByCode(batch.getBatchType()).getDesc() : "");
        vo.setBrandCode(batch.getBrandCode());
        vo.setBrandName(batch.getBrandName());
        vo.setStoreCode(batch.getStoreCode());
        vo.setStoreName(batch.getStoreName());
        vo.setBatchDate(batch.getBatchDate());
        vo.setTotalCount(batch.getTotalCount());
        vo.setSuccessCount(batch.getSuccessCount());
        vo.setManualCount(batch.getManualCount());
        vo.setFailCount(batch.getFailCount());
        vo.setSuccessRate(batch.getSuccessRate());
        vo.setSuccessRateText(batch.getSuccessRate() != null
                ? batch.getSuccessRate().setScale(2, RoundingMode.HALF_UP) + "%" : "");
        vo.setAbnormalStatistics(abnormalStats);
        vo.setTriggerType(batch.getTriggerType());
        vo.setTriggerTypeName(batch.getTriggerType() != null
                ? (batch.getTriggerType() == 1 ? "定时任务" : batch.getTriggerType() == 2 ? "手动触发" : "系统事件") : "");
        vo.setTriggerBy(batch.getTriggerBy());
        vo.setProcessStartTime(batch.getProcessStartTime());
        vo.setProcessEndTime(batch.getProcessEndTime());
        vo.setProcessCostTime(batch.getProcessStartTime() != null && batch.getProcessEndTime() != null
                ? java.time.Duration.between(batch.getProcessStartTime(), batch.getProcessEndTime()).toMillis() : null);
        vo.setProcessStatus(batch.getProcessStatus());
        vo.setProcessStatusName(batch.getProcessStatus() != null
                ? switch (batch.getProcessStatus()) {
            case 0 -> "待处理";
            case 1 -> "处理中";
            case 2 -> "处理完成";
            case 3 -> "处理异常";
            default -> "";
        } : "");
        vo.setRemark(batch.getRemark());
        vo.setCreateTime(batch.getCreateTime());

        if (abnormalStats != null && !abnormalStats.isEmpty()) {
            List<AbnormalStatItemVO> items = new ArrayList<>();
            for (var entry : abnormalStats.entrySet()) {
                AbnormalStatItemVO item = new AbnormalStatItemVO();
                item.setAbnormalCode(entry.getKey());
                item.setCount(entry.getValue());
                commonRepository.findAbnormalByCode(entry.getKey()).ifPresent(abnormal -> {
                    item.setAbnormalName(abnormal.getAbnormalName());
                    item.setDescription(abnormal.getDescription());
                    item.setHandleSuggestion(abnormal.getHandleSuggestion());
                });
                items.add(item);
            }
            vo.setAbnormalItems(items);
        }
        return vo;
    }
}
