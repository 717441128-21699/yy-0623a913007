package com.medicalaesthetic.service.service;

import com.alibaba.fastjson2.JSON;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.OperationLogQueryDTO;
import com.medicalaesthetic.domain.entity.OperationLog;
import com.medicalaesthetic.domain.vo.OperationLogVO;
import com.medicalaesthetic.common.vo.PageResult;
import com.medicalaesthetic.infrastructure.repository.CommonRepository;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final CommonRepository commonRepository;

    public void logOperation(String bizType, String bizNo, String operationType,
                             String operationDesc, String operatorCode,
                             String operatorName, Integer operatorType,
                             Object beforeData, Object afterData,
                             String requestParam, String responseResult,
                             Long costTime, Integer success, String errorMsg) {
        try {
            OperationLog operationLog = OperationLog.builder()
                    .logNo(NoGenerator.genLogNo())
                    .traceId(NoGenerator.genTraceId())
                    .bizType(bizType)
                    .bizNo(bizNo)
                    .operationType(operationType)
                    .operationDesc(operationDesc)
                    .operatorCode(operatorCode)
                    .operatorName(operatorName)
                    .operatorType(operatorType)
                    .beforeData(beforeData != null ? JSON.toJSONString(beforeData) : null)
                    .afterData(afterData != null ? JSON.toJSONString(afterData) : null)
                    .requestParam(requestParam)
                    .responseResult(responseResult)
                    .costTime(costTime)
                    .success(success)
                    .errorMsg(errorMsg)
                    .build();
            commonRepository.saveOperationLog(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }

    public void logOperation(String traceId, String bizType, String bizNo,
                             String operationType, String operationDesc,
                             String operatorCode, String operatorName,
                             Integer operatorType, Long costTime,
                             Integer success, String errorMsg) {
        try {
            OperationLog operationLog = OperationLog.builder()
                    .logNo(NoGenerator.genLogNo())
                    .traceId(traceId)
                    .bizType(bizType)
                    .bizNo(bizNo)
                    .operationType(operationType)
                    .operationDesc(operationDesc)
                    .operatorCode(operatorCode)
                    .operatorName(operatorName)
                    .operatorType(operatorType)
                    .costTime(costTime)
                    .success(success)
                    .errorMsg(errorMsg)
                    .build();
            commonRepository.saveOperationLog(operationLog);
        } catch (Exception e) {
            log.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }

    public PageResult<OperationLogVO> pageQuery(OperationLogQueryDTO query) {
        IPage<OperationLog> page = commonRepository.pageOperationLog(query);
        return PageResult.of(page, this::convertToVO);
    }

    public List<OperationLogVO> findByTraceId(String traceId) {
        List<OperationLog> logs = commonRepository.findLogsByTraceId(traceId);
        return logs.stream().map(this::convertToVO).toList();
    }

    private OperationLogVO convertToVO(OperationLog entity) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(entity.getId());
        vo.setLogNo(entity.getLogNo());
        vo.setTraceId(entity.getTraceId());
        vo.setBizType(entity.getBizType());
        vo.setBizTypeName(getBizTypeName(entity.getBizType()));
        vo.setBizNo(entity.getBizNo());
        vo.setOperationType(entity.getOperationType());
        vo.setOperationTypeName(getOperationTypeName(entity.getOperationType()));
        vo.setOperationDesc(entity.getOperationDesc());
        vo.setOperatorCode(entity.getOperatorCode());
        vo.setOperatorName(entity.getOperatorName());
        vo.setOperatorType(entity.getOperatorType());
        vo.setOperatorTypeName(entity.getOperatorType() != null
                ? (entity.getOperatorType() == 1 ? "系统" : "人工") : "");
        vo.setOperatorIp(entity.getOperatorIp());
        vo.setBeforeData(entity.getBeforeData());
        vo.setAfterData(entity.getAfterData());
        vo.setDiffData(entity.getDiffData());
        vo.setRequestParam(entity.getRequestParam());
        vo.setResponseResult(entity.getResponseResult());
        vo.setCostTime(entity.getCostTime());
        vo.setSuccess(entity.getSuccess());
        vo.setSuccessName(entity.getSuccess() != null && entity.getSuccess() == 1 ? "成功" : "失败");
        vo.setErrorMsg(entity.getErrorMsg());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    private String getBizTypeName(String bizType) {
        if (bizType == null) return "";
        return switch (bizType) {
            case "ORDER" -> "订单";
            case "SPLIT" -> "拆单";
            case "AUDIT" -> "审核";
            case "APPEAL" -> "申诉";
            case "RULE" -> "规则";
            case "CUSTOMER" -> "顾客";
            case "BATCH" -> "批次";
            default -> bizType;
        };
    }

    private String getOperationTypeName(String operationType) {
        if (operationType == null) return "";
        return switch (operationType) {
            case "CREATE" -> "创建";
            case "UPDATE" -> "更新";
            case "DELETE" -> "删除";
            case "CALC" -> "计算";
            case "SUBMIT" -> "提交";
            case "AUDIT" -> "审核";
            case "APPEAL" -> "申诉";
            case "SYNC" -> "同步";
            default -> operationType;
        };
    }
}
