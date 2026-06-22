package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.enums.AppealStatusEnum;
import com.medicalaesthetic.common.enums.ProcessStatusEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.AppealProcessDTO;
import com.medicalaesthetic.domain.dto.AppealStatusQueryDTO;
import com.medicalaesthetic.domain.dto.AppealSubmitDTO;
import com.medicalaesthetic.domain.entity.Appeal;
import com.medicalaesthetic.domain.entity.SplitResult;
import com.medicalaesthetic.domain.vo.AppealVO;
import com.medicalaesthetic.domain.vo.SplitResultSimpleVO;
import com.medicalaesthetic.domain.vo.SplitResultDetailVO;
import com.medicalaesthetic.domain.convert.SplitResultConvert;
import com.medicalaesthetic.infrastructure.repository.CommonRepository;
import com.medicalaesthetic.infrastructure.repository.SplitResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealService {

    private final CommonRepository commonRepository;
    private final SplitResultRepository splitResultRepository;
    private final SplitResultConvert splitResultConvert;
    private final OperationLogService operationLogService;

    @Transactional(rollbackFor = Exception.class)
    public AppealVO submitAppeal(AppealSubmitDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();
        String appealNo = NoGenerator.genAppealNo();

        try {
            Optional<SplitResult> splitResultOpt = splitResultRepository.findBySplitNo(dto.getSplitNo());
            if (splitResultOpt.isEmpty()) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND, "拆单结果不存在");
            }
            SplitResult splitResult = splitResultOpt.get();

            if (splitResult.getProcessStatus() != null
                    && splitResult.getProcessStatus() == ProcessStatusEnum.APPEALING.getCode()) {
                throw new BusinessException(ResultCode.APPEAL_STATUS_ERROR, "该拆单结果正在申诉处理中");
            }

            Appeal appeal = Appeal.builder()
                    .appealNo(appealNo)
                    .splitNo(dto.getSplitNo())
                    .orderCode(dto.getOrderCode())
                    .appellantCode(dto.getAppellantCode())
                    .appellantName(dto.getAppellantName())
                    .appellantType(dto.getAppellantType())
                    .appealTime(dto.getAppealTime() != null ? dto.getAppealTime() : LocalDateTime.now())
                    .appealType(dto.getAppealType())
                    .appealReason(dto.getAppealReason())
                    .appealAttachments(dto.getAppealAttachments() != null
                            ? String.join(",", dto.getAppealAttachments()) : null)
                    .expectedResult(dto.getExpectedResult())
                    .appealStatus(AppealStatusEnum.PENDING.getCode())
                    .remark(dto.getRemark())
                    .build();

            commonRepository.saveAppeal(appeal);
            splitResultRepository.updateProcessStatus(dto.getSplitNo(), ProcessStatusEnum.APPEALING.getCode());

            operationLogService.logOperation(traceId, "APPEAL", appealNo,
                    "SUBMIT", "提交申诉",
                    dto.getAppellantCode(), dto.getAppellantName(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return convertToAppealVO(appeal, splitResult);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "APPEAL", dto.getSplitNo(),
                    "SUBMIT", "提交申诉失败",
                    dto.getAppellantCode(), dto.getAppellantName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("提交申诉异常, splitNo:{}, error:{}", dto.getSplitNo(), e.getMessage(), e);
            operationLogService.logOperation(traceId, "APPEAL", dto.getSplitNo(),
                    "SUBMIT", "提交申诉异常",
                    dto.getAppellantCode(), dto.getAppellantName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public AppealVO processAppeal(AppealProcessDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        try {
            Optional<Appeal> appealOpt = commonRepository.findAppealByNo(dto.getAppealNo());
            if (appealOpt.isEmpty()) {
                throw new BusinessException(ResultCode.APPEAL_NOT_FOUND);
            }
            Appeal appeal = appealOpt.get();

            if (!AppealStatusEnum.PENDING.getCode().equals(appeal.getAppealStatus())
                    && !AppealStatusEnum.PROCESSING.getCode().equals(appeal.getAppealStatus())) {
                throw new BusinessException(ResultCode.APPEAL_STATUS_ERROR, "当前申诉状态不允许处理");
            }

            Integer newAppealStatus;
            if (dto.getHandleResult() == 1 || dto.getHandleResult() == 2) {
                newAppealStatus = AppealStatusEnum.HANDLED.getCode();
            } else {
                newAppealStatus = AppealStatusEnum.REJECTED.getCode();
            }

            commonRepository.updateAppealStatus(
                    dto.getAppealNo(),
                    newAppealStatus,
                    dto.getHandlerCode(),
                    dto.getHandlerName(),
                    dto.getHandleTime() != null ? dto.getHandleTime() : LocalDateTime.now(),
                    dto.getHandleOpinion(),
                    dto.getHandleResult(),
                    dto.getAdjustSplitNo()
            );

            appeal.setAppealStatus(newAppealStatus);
            appeal.setHandlerCode(dto.getHandlerCode());
            appeal.setHandlerName(dto.getHandlerName());
            appeal.setHandleTime(LocalDateTime.now());
            appeal.setHandleOpinion(dto.getHandleOpinion());
            appeal.setHandleResult(dto.getHandleResult());
            appeal.setAdjustSplitNo(dto.getAdjustSplitNo());

            if (dto.getHandleResult() == 1 || dto.getHandleResult() == 2) {
                splitResultRepository.updateProcessStatus(
                        appeal.getSplitNo(), ProcessStatusEnum.APPEAL_COMPLETED.getCode());
            } else {
                splitResultRepository.updateProcessStatus(
                        appeal.getSplitNo(), ProcessStatusEnum.AUDIT_PASSED.getCode());
            }

            SplitResult splitResult = splitResultRepository.findBySplitNo(appeal.getSplitNo()).orElse(null);

            operationLogService.logOperation(traceId, "APPEAL", dto.getAppealNo(),
                    "AUDIT", "申诉处理:" + (dto.getHandleResult() == 1 ? "支持申诉" :
                            dto.getHandleResult() == 2 ? "部分支持" : "驳回申诉"),
                    dto.getHandlerCode(), dto.getHandlerName(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return convertToAppealVO(appeal, splitResult);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "APPEAL", dto.getAppealNo(),
                    "AUDIT", "申诉处理失败",
                    dto.getHandlerCode(), dto.getHandlerName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("申诉处理异常, appealNo:{}, error:{}", dto.getAppealNo(), e.getMessage(), e);
            operationLogService.logOperation(traceId, "APPEAL", dto.getAppealNo(),
                    "AUDIT", "申诉处理异常",
                    dto.getHandlerCode(), dto.getHandlerName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, e.getMessage());
        }
    }

    public List<AppealVO> queryAppealsByAppellant(String appellantCode, AppealStatusQueryDTO query) {
        List<Appeal> appeals = commonRepository.findAppealsByAppellant(appellantCode, query);
        return appeals.stream()
                .map(appeal -> {
                    SplitResult splitResult = splitResultRepository.findBySplitNo(appeal.getSplitNo()).orElse(null);
                    return convertToAppealVO(appeal, splitResult);
                })
                .toList();
    }

    public AppealVO getAppealDetail(String appealNo) {
        Appeal appeal = commonRepository.findAppealByNo(appealNo)
                .orElseThrow(() -> new BusinessException(ResultCode.APPEAL_NOT_FOUND));
        SplitResult splitResult = splitResultRepository.findBySplitNo(appeal.getSplitNo()).orElse(null);
        return convertToAppealVO(appeal, splitResult);
    }

    private AppealVO convertToAppealVO(Appeal appeal, SplitResult splitResult) {
        AppealVO vo = new AppealVO();
        vo.setId(appeal.getId());
        vo.setAppealNo(appeal.getAppealNo());
        vo.setSplitNo(appeal.getSplitNo());
        vo.setOrderCode(appeal.getOrderCode());
        vo.setAppellantCode(appeal.getAppellantCode());
        vo.setAppellantName(appeal.getAppellantName());
        vo.setAppellantType(appeal.getAppellantType());
        vo.setAppellantTypeName(appeal.getAppellantType() != null
                ? (appeal.getAppellantType() == 1 ? "咨询师" : "运营") : "");
        vo.setAppealTime(appeal.getAppealTime());
        vo.setAppealType(appeal.getAppealType());
        vo.setAppealTypeName(getAppealTypeName(appeal.getAppealType()));
        vo.setAppealReason(appeal.getAppealReason());
        if (appeal.getAppealAttachments() != null && !appeal.getAppealAttachments().isEmpty()) {
            vo.setAppealAttachments(java.util.Arrays.asList(appeal.getAppealAttachments().split(",")));
        }
        vo.setExpectedResult(appeal.getExpectedResult());
        vo.setAppealStatus(appeal.getAppealStatus());
        AppealStatusEnum statusEnum = AppealStatusEnum.getByCode(appeal.getAppealStatus());
        vo.setAppealStatusName(statusEnum != null ? statusEnum.getDesc() : "");
        vo.setHandlerCode(appeal.getHandlerCode());
        vo.setHandlerName(appeal.getHandlerName());
        vo.setHandleTime(appeal.getHandleTime());
        vo.setHandleOpinion(appeal.getHandleOpinion());
        vo.setHandleResult(appeal.getHandleResult());
        vo.setHandleResultName(getHandleResultName(appeal.getHandleResult()));
        vo.setAdjustSplitNo(appeal.getAdjustSplitNo());
        vo.setAdjustAmount(BigDecimal.ZERO);
        vo.setRemark(appeal.getRemark());
        vo.setCreateTime(appeal.getCreateTime());

        if (splitResult != null) {
            SplitResultSimpleVO simpleVO = new SplitResultSimpleVO();
            simpleVO.setSplitNo(splitResult.getSplitNo());
            simpleVO.setOrderCode(splitResult.getOrderCode());
            simpleVO.setProcessStatus(splitResult.getProcessStatus());
            ProcessStatusEnum processStatusEnum = ProcessStatusEnum.getByCode(splitResult.getProcessStatus());
            simpleVO.setProcessStatusName(processStatusEnum != null ? processStatusEnum.getDesc() : "");
            simpleVO.setTotalSplitAmount(splitResult.getTotalSplitAmount());
            simpleVO.setCalcTime(splitResult.getCalcTime());
            List<SplitResultDetailVO> details = splitResultConvert.toSplitResultDetailVOList(
                    splitResultRepository.findDetailsBySplitNo(splitResult.getSplitNo()));
            simpleVO.setDetails(details);
            vo.setSplitResult(simpleVO);
        }

        return vo;
    }

    private String getAppealTypeName(Integer appealType) {
        if (appealType == null) return "";
        return switch (appealType) {
            case 1 -> "归属异议";
            case 2 -> "金额异议";
            case 3 -> "规则异议";
            case 4 -> "其他";
            default -> "未知";
        };
    }

    private String getHandleResultName(Integer handleResult) {
        if (handleResult == null) return "";
        return switch (handleResult) {
            case 1 -> "支持申诉";
            case 2 -> "部分支持";
            case 3 -> "驳回申诉";
            default -> "未知";
        };
    }
}
