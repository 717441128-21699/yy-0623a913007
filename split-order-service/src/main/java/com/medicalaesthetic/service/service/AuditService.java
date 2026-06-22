package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.enums.AuditStatusEnum;
import com.medicalaesthetic.common.enums.ProcessStatusEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.AuditProcessDTO;
import com.medicalaesthetic.domain.dto.AuditSubmitDTO;
import com.medicalaesthetic.domain.entity.*;
import com.medicalaesthetic.domain.vo.AuditRecordVO;
import com.medicalaesthetic.infrastructure.repository.CommonRepository;
import com.medicalaesthetic.infrastructure.repository.SplitResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final CommonRepository commonRepository;
    private final SplitResultRepository splitResultRepository;
    private final OperationLogService operationLogService;
    private final FinanceSyncService financeSyncService;

    @Transactional(rollbackFor = Exception.class)
    public AuditRecordVO submitAudit(AuditSubmitDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();
        String auditNo = NoGenerator.genAuditNo();

        try {
            SplitResult splitResult = validateAndGetSplitResult(dto);
            if (splitResult.getProcessStatus() != null
                    && splitResult.getProcessStatus() == ProcessStatusEnum.AUDITING.getCode()) {
                throw new BusinessException(ResultCode.AUDIT_ALREADY_DONE, "该业务正在审核中");
            }

            AuditRecord record = AuditRecord.builder()
                    .auditNo(auditNo)
                    .bizType(dto.getBizType())
                    .bizNo(dto.getBizNo())
                    .orderCode(splitResult != null ? splitResult.getOrderCode() : null)
                    .auditLevel(dto.getAuditLevel() != null ? dto.getAuditLevel() : 1)
                    .auditStatus(AuditStatusEnum.PENDING.getCode())
                    .submitBy(dto.getSubmitBy())
                    .submitTime(dto.getSubmitTime() != null ? dto.getSubmitTime() : LocalDateTime.now())
                    .adjustDetail(dto.getAdjustDetail() != null ? dto.getAdjustDetail() :
                            com.alibaba.fastjson2.JSON.toJSONString(dto.getAdjusts()))
                    .previousAuditId(dto.getBizType() != null && dto.getBizType() == 2 ? getLastAuditId(dto.getBizNo()) : null)
                    .remark(dto.getRemark())
                    .build();

            commonRepository.saveAuditRecord(record);

            splitResultRepository.updateProcessStatus(dto.getBizNo(), ProcessStatusEnum.AUDITING.getCode());

            operationLogService.logOperation(traceId, "AUDIT", auditNo,
                    "SUBMIT", "提交审核",
                    dto.getSubmitBy(), dto.getSubmitBy(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return convertToAuditRecordVO(record);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "AUDIT", dto.getBizNo(),
                    "SUBMIT", "提交审核失败",
                    dto.getSubmitBy(), dto.getSubmitBy(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("提交审核异常, bizNo:{}, error:{}", dto.getBizNo(), e.getMessage(), e);
            operationLogService.logOperation(traceId, "AUDIT", dto.getBizNo(),
                    "SUBMIT", "提交审核异常",
                    dto.getSubmitBy(), dto.getSubmitBy(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public AuditRecordVO processAudit(AuditProcessDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        try {
            Optional<AuditRecord> recordOpt = commonRepository.findAuditByNo(dto.getAuditNo());
            if (recordOpt.isEmpty()) {
                throw new BusinessException(ResultCode.AUDIT_NOT_FOUND);
            }
            AuditRecord record = recordOpt.get();

            if (AuditStatusEnum.PASSED.getCode().equals(record.getAuditStatus())
                    || AuditStatusEnum.REJECTED.getCode().equals(record.getAuditStatus())) {
                throw new BusinessException(ResultCode.AUDIT_ALREADY_DONE);
            }

            Integer auditStatus = dto.getAuditResult() == 1
                    ? AuditStatusEnum.PASSED.getCode()
                    : AuditStatusEnum.REJECTED.getCode();

            commonRepository.updateAuditStatus(
                    dto.getAuditNo(),
                    auditStatus,
                    dto.getAuditorCode(),
                    dto.getAuditorName(),
                    dto.getAuditTime() != null ? dto.getAuditTime() : LocalDateTime.now(),
                    dto.getAuditOpinion()
            );

            Integer processStatus;
            if (AuditStatusEnum.PASSED.getCode().equals(auditStatus)) {
                processStatus = ProcessStatusEnum.AUDIT_PASSED.getCode();
            } else {
                processStatus = ProcessStatusEnum.AUDIT_REJECTED.getCode();
            }

            splitResultRepository.updateAuditStatus(
                    record.getBizNo(), auditStatus, processStatus);

            if (AuditStatusEnum.PASSED.getCode().equals(auditStatus)) {
                financeSyncService.triggerFinanceSync(record.getBizNo(), record.getOrderCode());
            }

            record.setAuditStatus(auditStatus);
            record.setAuditorCode(dto.getAuditorCode());
            record.setAuditorName(dto.getAuditorName());
            record.setAuditTime(LocalDateTime.now());
            record.setAuditOpinion(dto.getAuditOpinion());

            operationLogService.logOperation(traceId, "AUDIT", dto.getAuditNo(),
                    "AUDIT", "审核处理:" + (auditStatus == 2 ? "通过" : "拒绝"),
                    dto.getAuditorCode(), dto.getAuditorName(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return convertToAuditRecordVO(record);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "AUDIT", dto.getAuditNo(),
                    "AUDIT", "审核处理失败",
                    dto.getAuditorCode(), dto.getAuditorName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("审核处理异常, auditNo:{}, error:{}", dto.getAuditNo(), e.getMessage(), e);
            operationLogService.logOperation(traceId, "AUDIT", dto.getAuditNo(),
                    "AUDIT", "审核处理异常",
                    dto.getAuditorCode(), dto.getAuditorName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    public List<AuditRecordVO> getAuditHistory(Integer bizType, String bizNo) {
        List<AuditRecord> records = commonRepository.findAuditsByBiz(bizType, bizNo);
        return records.stream().map(this::convertToAuditRecordVO).toList();
    }

    public AuditRecordVO getAuditDetail(String auditNo) {
        AuditRecord record = commonRepository.findAuditByNo(auditNo)
                .orElseThrow(() -> new BusinessException(ResultCode.AUDIT_NOT_FOUND));
        return convertToAuditRecordVO(record);
    }

    private SplitResult validateAndGetSplitResult(AuditSubmitDTO dto) {
        if (dto.getBizType() == null || dto.getBizNo() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        if (dto.getBizType() == 1 || dto.getBizType() == 2) {
            Optional<SplitResult> splitResultOpt = splitResultRepository.findBySplitNo(dto.getBizNo());
            if (splitResultOpt.isEmpty()) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND, "拆单结果不存在");
            }
            return splitResultOpt.get();
        }
        return null;
    }

    private Long getLastAuditId(String bizNo) {
        Optional<SplitResult> splitResultOpt = splitResultRepository.findBySplitNo(bizNo);
        if (splitResultOpt.isEmpty()) {
            return null;
        }
        List<AuditRecord> audits = commonRepository.findAuditsByBiz(1, bizNo);
        return audits.isEmpty() ? null : audits.get(0).getId();
    }

    private AuditRecordVO convertToAuditRecordVO(AuditRecord record) {
        AuditRecordVO vo = new AuditRecordVO();
        vo.setId(record.getId());
        vo.setAuditNo(record.getAuditNo());
        vo.setBizType(record.getBizType());
        vo.setBizTypeName(record.getBizType() != null
                ? (record.getBizType() == 1 ? "拆单审核" : record.getBizType() == 2 ? "申诉审核" : "其他审核") : "");
        vo.setBizNo(record.getBizNo());
        vo.setOrderCode(record.getOrderCode());
        vo.setAuditLevel(record.getAuditLevel());
        vo.setAuditLevelName(record.getAuditLevel() != null
                ? "一级审核".replace("一", switch (record.getAuditLevel()) {
            case 1 -> "一";
            case 2 -> "二";
            case 3 -> "三";
            default -> "未知";
        }) : "");
        vo.setAuditStatus(record.getAuditStatus());
        AuditStatusEnum statusEnum = AuditStatusEnum.getByCode(record.getAuditStatus());
        vo.setAuditStatusName(statusEnum != null ? statusEnum.getDesc() : "");
        vo.setSubmitBy(record.getSubmitBy());
        vo.setSubmitByName(record.getSubmitBy());
        vo.setSubmitTime(record.getSubmitTime());
        vo.setAuditorCode(record.getAuditorCode());
        vo.setAuditorName(record.getAuditorName());
        vo.setAuditTime(record.getAuditTime());
        vo.setAuditOpinion(record.getAuditOpinion());
        if (record.getAuditAttachments() != null && !record.getAuditAttachments().isEmpty()) {
            vo.setAuditAttachments(java.util.Arrays.asList(record.getAuditAttachments().split(",")));
        }
        vo.setAdjustDetail(record.getAdjustDetail());
        vo.setPreviousAuditId(record.getPreviousAuditId());
        vo.setRemark(record.getRemark());
        vo.setCreateTime(record.getCreateTime());
        return vo;
    }
}
