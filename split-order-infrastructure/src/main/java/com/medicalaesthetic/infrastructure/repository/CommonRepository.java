package com.medicalaesthetic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicalaesthetic.domain.dto.*;
import com.medicalaesthetic.domain.entity.*;
import com.medicalaesthetic.infrastructure.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CommonRepository {

    private final AuditRecordMapper auditRecordMapper;
    private final AppealMapper appealMapper;
    private final BatchProcessMapper batchProcessMapper;
    private final OperationLogMapper operationLogMapper;
    private final FinanceSyncMapper financeSyncMapper;
    private final AbnormalCodeMapper abnormalCodeMapper;

    public void saveAuditRecord(AuditRecord record) {
        if (record.getId() == null) {
            auditRecordMapper.insert(record);
        } else {
            auditRecordMapper.updateById(record);
        }
    }

    public Optional<AuditRecord> findAuditByNo(String auditNo) {
        AuditRecord record = auditRecordMapper.selectOne(
                new LambdaQueryWrapper<AuditRecord>().eq(AuditRecord::getAuditNo, auditNo)
        );
        return Optional.ofNullable(record);
    }

    public List<AuditRecord> findAuditsByBiz(Integer bizType, String bizNo) {
        return auditRecordMapper.selectList(
                new LambdaQueryWrapper<AuditRecord>()
                        .eq(AuditRecord::getBizType, bizType)
                        .eq(AuditRecord::getBizNo, bizNo)
                        .orderByDesc(AuditRecord::getSubmitTime)
        );
    }

    public void updateAuditStatus(String auditNo, Integer auditStatus,
                                String auditorCode, String auditorName,
                                LocalDateTime auditTime, String auditOpinion) {
        AuditRecord record = new AuditRecord();
        record.setAuditStatus(auditStatus);
        record.setAuditorCode(auditorCode);
        record.setAuditorName(auditorName);
        record.setAuditTime(auditTime);
        record.setAuditOpinion(auditOpinion);
        auditRecordMapper.update(record,
                new LambdaQueryWrapper<AuditRecord>().eq(AuditRecord::getAuditNo, auditNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveAppeal(Appeal appeal) {
        if (appeal.getId() == null) {
            appealMapper.insert(appeal);
        } else {
            appealMapper.updateById(appeal);
        }
    }

    public Optional<Appeal> findAppealByNo(String appealNo) {
        Appeal appeal = appealMapper.selectOne(
                new LambdaQueryWrapper<Appeal>().eq(Appeal::getAppealNo, appealNo)
        );
        return Optional.ofNullable(appeal);
    }

    public List<Appeal> findAppealsByAppellant(String appellantCode, AppealStatusQueryDTO query) {
        LambdaQueryWrapper<Appeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Appeal::getAppellantCode, appellantCode);
        if (query.getAppealStatus() != null) {
            wrapper.eq(Appeal::getAppealStatus, query.getAppealStatus());
        }
        if (query.getAppealType() != null) {
            wrapper.eq(Appeal::getAppealType, query.getAppealType());
        }
        if (query.getAppealStartTime() != null) {
            wrapper.ge(Appeal::getAppealTime, query.getAppealStartTime());
        }
        if (query.getAppealEndTime() != null) {
            wrapper.le(Appeal::getAppealTime, query.getAppealEndTime());
        }
        wrapper.orderByDesc(Appeal::getAppealTime);
        return appealMapper.selectList(wrapper);
    }

    public void updateAppealStatus(String appealNo, Integer appealStatus,
                                   String handlerCode, String handlerName,
                                   LocalDateTime handleTime, String handleOpinion,
                                   Integer handleResult, String adjustSplitNo) {
        Appeal appeal = new Appeal();
        appeal.setAppealStatus(appealStatus);
        appeal.setHandlerCode(handlerCode);
        appeal.setHandlerName(handlerName);
        appeal.setHandleTime(handleTime);
        appeal.setHandleOpinion(handleOpinion);
        appeal.setHandleResult(handleResult);
        appeal.setAdjustSplitNo(adjustSplitNo);
        appealMapper.update(appeal,
                new LambdaQueryWrapper<Appeal>().eq(Appeal::getAppealNo, appealNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveBatchProcess(BatchProcess batch) {
        if (batch.getId() == null) {
            batchProcessMapper.insert(batch);
        } else {
            batchProcessMapper.updateById(batch);
        }
    }

    public Optional<BatchProcess> findBatchByNo(String batchNo) {
        BatchProcess batch = batchProcessMapper.selectOne(
                new LambdaQueryWrapper<BatchProcess>().eq(BatchProcess::getBatchNo, batchNo)
        );
        return Optional.ofNullable(batch);
    }

    public IPage<BatchProcess> pageBatchProcess(BatchProcessQueryDTO query) {
        LambdaQueryWrapper<BatchProcess> wrapper = new LambdaQueryWrapper<>();
        if (query.getBatchNo() != null && !query.getBatchNo().isEmpty()) {
            wrapper.eq(BatchProcess::getBatchNo, query.getBatchNo());
        }
        if (query.getBatchType() != null) {
            wrapper.eq(BatchProcess::getBatchType, query.getBatchType());
        }
        if (query.getProcessStatus() != null) {
            wrapper.eq(BatchProcess::getProcessStatus, query.getProcessStatus());
        }
        if (query.getBrandCode() != null && !query.getBrandCode().isEmpty()) {
            wrapper.eq(BatchProcess::getBrandCode, query.getBrandCode());
        }
        if (query.getStoreCode() != null && !query.getStoreCode().isEmpty()) {
            wrapper.eq(BatchProcess::getStoreCode, query.getStoreCode());
        }
        if (query.getBatchDateStart() != null) {
            wrapper.ge(BatchProcess::getBatchDate, query.getBatchDateStart());
        }
        if (query.getBatchDateEnd() != null) {
            wrapper.le(BatchProcess::getBatchDate, query.getBatchDateEnd());
        }
        wrapper.orderByDesc(BatchProcess::getCreateTime);
        Page<BatchProcess> page = new Page<>(query.getPageNum(), query.getPageSize());
        return batchProcessMapper.selectPage(page, wrapper);
    }

    public void saveOperationLog(OperationLog log) {
        operationLogMapper.insert(log);
    }

    public IPage<OperationLog> pageOperationLog(OperationLogQueryDTO query) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (query.getTraceId() != null && !query.getTraceId().isEmpty()) {
            wrapper.eq(OperationLog::getTraceId, query.getTraceId());
        }
        if (query.getBizType() != null && !query.getBizType().isEmpty()) {
            wrapper.eq(OperationLog::getBizType, query.getBizType());
        }
        if (query.getBizNo() != null && !query.getBizNo().isEmpty()) {
            wrapper.eq(OperationLog::getBizNo, query.getBizNo());
        }
        if (query.getOperationType() != null && !query.getOperationType().isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, query.getOperationType());
        }
        if (query.getOperatorCode() != null && !query.getOperatorCode().isEmpty()) {
            wrapper.eq(OperationLog::getOperatorCode, query.getOperatorCode());
        }
        if (query.getOperatorType() != null) {
            wrapper.eq(OperationLog::getOperatorType, query.getOperatorType());
        }
        if (query.getSuccess() != null) {
            wrapper.eq(OperationLog::getSuccess, query.getSuccess());
        }
        if (query.getCreateTimeStart() != null) {
            wrapper.ge(OperationLog::getCreateTime, query.getCreateTimeStart());
        }
        if (query.getCreateTimeEnd() != null) {
            wrapper.le(OperationLog::getCreateTime, query.getCreateTimeEnd());
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        return operationLogMapper.selectPage(page, wrapper);
    }

    public List<OperationLog> findLogsByTraceId(String traceId) {
        return operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>()
                        .eq(OperationLog::getTraceId, traceId)
                        .orderByAsc(OperationLog::getCreateTime)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveFinanceSync(FinanceSync sync) {
        if (sync.getId() == null) {
            financeSyncMapper.insert(sync);
        } else {
            financeSyncMapper.updateById(sync);
        }
    }

    public Optional<FinanceSync> findFinanceBySyncNo(String syncNo) {
        FinanceSync sync = financeSyncMapper.selectOne(
                new LambdaQueryWrapper<FinanceSync>().eq(FinanceSync::getSyncNo, syncNo)
        );
        return Optional.ofNullable(sync);
    }

    public List<FinanceSync> findPendingFinanceSyncs(int limit) {
        return financeSyncMapper.selectList(
                new LambdaQueryWrapper<FinanceSync>()
                        .in(FinanceSync::getSyncStatus, 0, 3)
                        .lt(FinanceSync::getRetryCount, 5)
                        .orderByAsc(FinanceSync::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }

    public void updateFinanceSyncStatus(String syncNo, Integer syncStatus,
                                      LocalDateTime syncTime, String financeVoucherNo,
                                      String financeResponse,
                                      Integer retryCount, String errorMsg) {
        FinanceSync sync = new FinanceSync();
        sync.setSyncStatus(syncStatus);
        sync.setSyncTime(syncTime);
        sync.setFinanceVoucherNo(financeVoucherNo);
        sync.setFinanceResponse(financeResponse);
        sync.setRetryCount(retryCount);
        sync.setErrorMsg(errorMsg);
        financeSyncMapper.update(sync,
                new LambdaQueryWrapper<FinanceSync>().eq(FinanceSync::getSyncNo, syncNo));
    }

    public List<AbnormalCode> findAllActiveAbnormalCodes() {
        return abnormalCodeMapper.selectList(
                new LambdaQueryWrapper<AbnormalCode>().eq(AbnormalCode::getStatus, 1)
        );
    }

    public Optional<AbnormalCode> findAbnormalByCode(String abnormalCode) {
        AbnormalCode code = abnormalCodeMapper.selectOne(
                new LambdaQueryWrapper<AbnormalCode>().eq(AbnormalCode::getAbnormalCode, abnormalCode)
        );
        return Optional.ofNullable(code);
    }
}
