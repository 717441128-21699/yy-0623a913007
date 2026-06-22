package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.enums.ProcessStatusEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.entity.FinanceSync;
import com.medicalaesthetic.domain.entity.SplitResult;
import com.medicalaesthetic.domain.entity.SplitResultDetail;
import com.medicalaesthetic.infrastructure.repository.CommonRepository;
import com.medicalaesthetic.infrastructure.repository.OrderRepository;
import com.medicalaesthetic.infrastructure.repository.SplitResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceSyncService {

    private final CommonRepository commonRepository;
    private final SplitResultRepository splitResultRepository;
    private final OrderRepository orderRepository;
    private final OperationLogService operationLogService;

    @Transactional(rollbackFor = Exception.class)
    public String triggerFinanceSync(String splitNo, String orderCode) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        try {
            SplitResult splitResult = splitResultRepository.findBySplitNo(splitNo)
                    .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND, "拆单结果不存在"));

            if (!ProcessStatusEnum.AUDIT_PASSED.getCode().equals(splitResult.getProcessStatus())) {
                log.warn("拆单结果未审核通过，暂不同步财务: {}", splitNo);
                return null;
            }

            List<SplitResultDetail> details = splitResultRepository.findDetailsBySplitNo(splitNo);

            FinanceSync sync = FinanceSync.builder()
                    .syncNo(NoGenerator.genFinanceNo())
                    .splitNo(splitNo)
                    .orderCode(orderCode != null ? orderCode : splitResult.getOrderCode())
                    .syncType(1)
                    .syncStatus(1)
                    .syncContent(buildSyncContent(splitResult, details))
                    .retryCount(0)
                    .build();

            commonRepository.saveFinanceSync(sync);

            doSyncFinance(sync);

            operationLogService.logOperation(traceId, "ORDER", sync.getSyncNo(),
                    "SYNC", "触发财务同步",
                    "SYSTEM", "系统", 1,
                    System.currentTimeMillis() - startTime, 1, null);

            return sync.getSyncNo();

        } catch (Exception e) {
            log.error("触发财务同步异常, splitNo:{}, error:{}", splitNo, e.getMessage(), e);
            throw new BusinessException(ResultCode.FINANCE_SYNC_ERROR, e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void processPendingSyncs() {
        List<FinanceSync> pendingSyncs = commonRepository.findPendingFinanceSyncs(100);
        log.info("处理待同步财务记录数: {}", pendingSyncs.size());

        for (FinanceSync sync : pendingSyncs) {
            try {
                doSyncFinance(sync);
            } catch (Exception e) {
                log.error("财务同步失败, syncNo:{}, error:{}", sync.getSyncNo(), e.getMessage());
                handleSyncFailure(sync, e.getMessage());
            }
        }
    }

    private void doSyncFinance(FinanceSync sync) {
        log.info("执行财务同步, syncNo: {}", sync.getSyncNo());

        boolean success = callFinanceSystem(sync);

        if (success) {
            String voucherNo = "FV" + System.currentTimeMillis();
            commonRepository.updateFinanceSyncStatus(
                    sync.getSyncNo(),
                    2,
                    LocalDateTime.now(),
                    voucherNo,
                    "同步成功",
                    sync.getRetryCount() + 1,
                    null
            );
            orderRepository.updateSyncFinanceStatus(sync.getOrderCode(), 2, LocalDateTime.now());
            log.info("财务同步成功, syncNo:{}, voucherNo:{}", sync.getSyncNo(), voucherNo);
        } else {
            throw new BusinessException(ResultCode.FINANCE_SYNC_ERROR);
        }
    }

    private boolean callFinanceSystem(FinanceSync sync) {
        log.info("调用财务系统接口, syncNo:{}", sync.getSyncNo());
        return true;
    }

    private void handleSyncFailure(FinanceSync sync, String errorMsg) {
        int newRetryCount = sync.getRetryCount() + 1;
        Integer newStatus = newRetryCount >= 5 ? 3 : 0;

        commonRepository.updateFinanceSyncStatus(
                sync.getSyncNo(),
                newStatus,
                null,
                null,
                errorMsg,
                newRetryCount,
                errorMsg
        );
    }

    private String buildSyncContent(SplitResult splitResult, List<SplitResultDetail> details) {
        java.util.Map<String, Object> content = new java.util.LinkedHashMap<>();
        content.put("splitNo", splitResult.getSplitNo());
        content.put("orderCode", splitResult.getOrderCode());
        content.put("totalSplitAmount", splitResult.getTotalSplitAmount() != null ? splitResult.getTotalSplitAmount() : BigDecimal.ZERO);
        content.put("calcTime", splitResult.getCalcTime());
        java.util.List<java.util.Map<String, Object>> detailList = new java.util.ArrayList<>();
        for (SplitResultDetail d : details) {
            java.util.Map<String, Object> detailMap = new java.util.LinkedHashMap<>();
            detailMap.put("consultantCode", d.getConsultantCode());
            detailMap.put("consultantName", d.getConsultantName());
            detailMap.put("ownershipType", d.getOwnershipType());
            detailMap.put("splitRatio", d.getSplitRatio());
            detailMap.put("splitAmount", d.getSplitAmount());
            detailMap.put("performanceAmount", d.getPerformanceAmount());
            detailMap.put("storeCode", d.getStoreCode());
            detailMap.put("performanceStoreCode", d.getPerformanceStoreCode());
            detailList.add(detailMap);
        }
        content.put("details", detailList);
        return com.alibaba.fastjson2.JSON.toJSONString(content);
    }
}
