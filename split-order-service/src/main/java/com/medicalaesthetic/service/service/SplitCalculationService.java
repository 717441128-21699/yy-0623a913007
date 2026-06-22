package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.constant.SplitConstants;
import com.medicalaesthetic.common.enums.BatchTypeEnum;
import com.medicalaesthetic.common.enums.ProcessStatusEnum;
import com.medicalaesthetic.common.enums.SplitStatusEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.*;
import com.medicalaesthetic.domain.entity.*;
import com.medicalaesthetic.domain.vo.*;
import com.medicalaesthetic.domain.convert.SplitResultConvert;
import com.medicalaesthetic.common.vo.PageResult;
import com.medicalaesthetic.infrastructure.repository.*;
import com.medicalaesthetic.ruleengine.context.SplitContext;
import com.medicalaesthetic.ruleengine.engine.SplitCalculateEngine;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SplitCalculationService {

    private final SplitCalculateEngine splitCalculateEngine;
    private final SplitResultRepository splitResultRepository;
    private final OrderRepository orderRepository;
    private final CommonRepository commonRepository;
    private final SplitResultConvert splitResultConvert;
    private final OperationLogService operationLogService;
    private final RedissonClient redissonClient;

    @Transactional(rollbackFor = Exception.class)
    public SplitResultVO calculateSingleOrder(String orderCode, String operatorCode,
                                              String operatorName) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();
        String splitBatchNo = NoGenerator.genBatchNo();

        String lockKey = SplitConstants.LOCK_ORDER_PREFIX + orderCode;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            orderRepository.updateSplitStatus(orderCode, SplitStatusEnum.PROCESSING.getCode(), splitBatchNo);

            SplitContext context = splitCalculateEngine.execute(orderCode, splitBatchNo, traceId);

            SplitResult resultEntity = splitCalculateEngine.buildSplitResultEntity(context);
            resultEntity.setSplitNo(NoGenerator.genSplitNo());
            resultEntity.setCalcBy(operatorCode != null ? operatorCode : "SYSTEM");

            List<SplitResultDetail> details = context.getResultDetails() != null
                    ? context.getResultDetails() : new ArrayList<>();
            if (!details.isEmpty()) {
                details.forEach(d -> d.setSplitNo(resultEntity.getSplitNo()));
            }

            splitResultRepository.replaceSplitResult(resultEntity, details);

            Integer finalSplitStatus = context.isManualProcess()
                    ? SplitStatusEnum.NEED_MANUAL.getCode()
                    : SplitStatusEnum.COMPLETED.getCode();
            orderRepository.updateSplitStatus(orderCode, finalSplitStatus, splitBatchNo);

            operationLogService.logOperation(traceId, "SPLIT", resultEntity.getSplitNo(),
                    "CALC", "订单拆单计算",
                    operatorCode != null ? operatorCode : "SYSTEM",
                    operatorName != null ? operatorName : "系统",
                    operatorCode != null ? 2 : 1,
                    System.currentTimeMillis() - startTime, 1, null);

            return buildSplitResultVO(resultEntity, details, context.getOrder());

        } catch (BusinessException e) {
            orderRepository.updateSplitStatus(orderCode, SplitStatusEnum.FAILED.getCode(), null);
            operationLogService.logOperation(traceId, "SPLIT", orderCode,
                    "CALC", "订单拆单计算失败",
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("订单拆单计算异常, orderCode:{}, error:{}", orderCode, e.getMessage(), e);
            orderRepository.updateSplitStatus(orderCode, SplitStatusEnum.FAILED.getCode(), null);
            operationLogService.logOperation(traceId, "SPLIT", orderCode,
                    "CALC", "订单拆单计算异常",
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SPLIT_CALC_ERROR, e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public BatchProcessVO batchCalculate(String brandCode, String storeCode,
                                         LocalDateTime startTime, LocalDateTime endTime,
                                         int limit, Integer batchType,
                                         String operatorCode, String operatorName) {
        long startTimeMs = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();
        String batchNo = NoGenerator.genBatchNo();

        BatchProcess batchProcess = BatchProcess.builder()
                .batchNo(batchNo)
                .batchType(batchType != null ? batchType : BatchTypeEnum.DAILY_SPLIT.getCode())
                .brandCode(brandCode)
                .brandName(brandCode)
                .storeCode(storeCode)
                .storeName(storeCode)
                .batchDate(LocalDate.now())
                .triggerType(operatorCode != null ? 2 : 1)
                .triggerBy(operatorCode != null ? operatorCode : "SYSTEM")
                .processStatus(1)
                .processStartTime(LocalDateTime.now())
                .totalCount(0)
                .successCount(0)
                .manualCount(0)
                .failCount(0)
                .build();
        commonRepository.saveBatchProcess(batchProcess);

        List<Order> orders = orderRepository.findPendingSplitOrders(
                brandCode, storeCode, startTime, endTime, limit);

        int totalCount = orders.size();
        int successCount = 0;
        int manualCount = 0;
        int failCount = 0;
        Map<String, Integer> abnormalStats = new HashMap<>();

        for (Order order : orders) {
            try {
                orderRepository.updateSplitStatus(order.getOrderCode(),
                        SplitStatusEnum.PROCESSING.getCode(), batchNo);

                SplitContext context = splitCalculateEngine.execute(
                        order.getOrderCode(), batchNo, traceId);

                SplitResult resultEntity = splitCalculateEngine.buildSplitResultEntity(context);
                resultEntity.setSplitNo(NoGenerator.genSplitNo());

                List<SplitResultDetail> details = context.getResultDetails() != null
                        ? context.getResultDetails() : new ArrayList<>();
                if (!details.isEmpty()) {
                    details.forEach(d -> d.setSplitNo(resultEntity.getSplitNo()));
                }

                splitResultRepository.replaceSplitResult(resultEntity, details);

                Integer finalSplitStatus = context.isManualProcess()
                        ? SplitStatusEnum.NEED_MANUAL.getCode()
                        : SplitStatusEnum.COMPLETED.getCode();
                orderRepository.updateSplitStatus(order.getOrderCode(), finalSplitStatus, batchNo);

                if (context.isManualProcess()) {
                    manualCount++;
                    if (context.getAbnormalInfos() != null) {
                        for (var abnormal : context.getAbnormalInfos()) {
                            abnormalStats.merge(abnormal.getAbnormalCode(), 1, Integer::sum);
                        }
                    }
                } else {
                    successCount++;
                }

            } catch (Exception e) {
                log.error("批量拆单异常, orderCode:{}, error:{}", order.getOrderCode(), e.getMessage());
                failCount++;
                orderRepository.updateSplitStatus(order.getOrderCode(),
                        SplitStatusEnum.FAILED.getCode(), batchNo);
                abnormalStats.merge("SYS_001", 1, Integer::sum);
            }
        }

        batchProcess.setTotalCount(totalCount);
        batchProcess.setSuccessCount(successCount);
        batchProcess.setManualCount(manualCount);
        batchProcess.setFailCount(failCount);
        batchProcess.setSuccessRate(totalCount > 0
                ? BigDecimal.valueOf(successCount + manualCount)
                .divide(BigDecimal.valueOf(totalCount), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO);
        batchProcess.setAbnormalStatistics(abnormalStats.isEmpty() ? null
                : com.alibaba.fastjson2.JSON.toJSONString(abnormalStats));
        batchProcess.setProcessStatus(2);
        batchProcess.setProcessEndTime(LocalDateTime.now());
        commonRepository.saveBatchProcess(batchProcess);

        operationLogService.logOperation(traceId, "BATCH", batchNo,
                "CALC", "批量拆单计算",
                operatorCode != null ? operatorCode : "SYSTEM",
                operatorName != null ? operatorName : "系统",
                operatorCode != null ? 2 : 1,
                System.currentTimeMillis() - startTimeMs, 1, null);

        return convertToBatchProcessVO(batchProcess, abnormalStats);
    }

    @Transactional(rollbackFor = Exception.class)
    public SplitResultVO processManualSplit(ManualSplitDTO dto) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();
        String orderCode = dto.getOrderCode();

        String lockKey = SplitConstants.LOCK_ORDER_PREFIX + orderCode;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            Order order = orderRepository.findByOrderCode(orderCode)
                    .orElseThrow(() -> new BusinessException(ResultCode.ORDER_NOT_FOUND));

            SplitResult resultEntity = SplitResult.builder()
                    .splitNo(NoGenerator.genSplitNo())
                    .orderCode(orderCode)
                    .splitBatchNo(dto.getSplitBatchNo())
                    .calcVersion(getNextCalcVersion(orderCode))
                    .isManualProcess(1)
                    .processStatus(ProcessStatusEnum.PENDING_AUDIT.getCode())
                    .totalSplitAmount(dto.getTotalSplitAmount())
                    .verifyAmount(order.getActualAmount())
                    .isAmountMatch(dto.getTotalSplitAmount().compareTo(order.getActualAmount()) == 0 ? 1 : 0)
                    .remark(dto.getRemark())
                    .calcTime(LocalDateTime.now())
                    .calcBy(dto.getOperatorCode())
                    .build();

            List<SplitResultDetail> details = buildManualDetails(dto, resultEntity.getSplitNo());

            splitResultRepository.replaceSplitResult(resultEntity, details);
            orderRepository.updateSplitStatus(orderCode,
                    SplitStatusEnum.COMPLETED.getCode(), dto.getSplitBatchNo());

            operationLogService.logOperation(traceId, "SPLIT", resultEntity.getSplitNo(),
                    "UPDATE", "人工拆单处理",
                    dto.getOperatorCode(), dto.getOperatorName(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return buildSplitResultVO(resultEntity, details, order);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "SPLIT", orderCode,
                    "UPDATE", "人工拆单失败",
                    dto.getOperatorCode(), dto.getOperatorName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public PageResult<SplitResultVO> pageQuery(SplitResultQueryDTO query) {
        IPage<SplitResult> page = splitResultRepository.pageQuery(query);
        return PageResult.of(page, entity -> {
            SplitResultVO vo = splitResultConvert.toSplitResultVO(entity);
            if (vo != null) {
                vo.setDetails(splitResultConvert.toSplitResultDetailVOList(
                        splitResultRepository.findDetailsBySplitNo(entity.getSplitNo())));
            }
            return vo;
        });
    }

    public SplitResultVO getSplitResultDetail(String splitNo) {
        SplitResult result = splitResultRepository.findBySplitNo(splitNo)
                .orElseThrow(() -> new BusinessException(ResultCode.DATA_NOT_FOUND));
        List<SplitResultDetail> details = splitResultRepository.findDetailsBySplitNo(splitNo);
        Order order = orderRepository.findByOrderCode(result.getOrderCode()).orElse(null);
        return buildSplitResultVO(result, details, order);
    }

    public List<SplitResultVO> getSplitResultsByOrder(String orderCode) {
        List<SplitResult> results = splitResultRepository.findByOrderCode(orderCode);
        return results.stream()
                .map(r -> buildSplitResultVO(r,
                        splitResultRepository.findDetailsBySplitNo(r.getSplitNo()),
                        null))
                .toList();
    }

    public PageResult<ConsultantPerformanceVO> queryConsultantPerformance(ConsultantPerformanceQueryDTO query) {
        String consultantCode = query.getConsultantCode();
        String storeCode = query.getStoreCode();

        SplitResultQueryDTO splitQuery = new SplitResultQueryDTO();
        splitQuery.setConsultantCode(consultantCode);
        splitQuery.setStoreCode(storeCode);
        splitQuery.setOwnershipType(query.getOwnershipType());
        splitQuery.setCalcStartTime(query.getCalcStartTime());
        splitQuery.setCalcEndTime(query.getCalcEndTime());
        splitQuery.setPageNum(query.getPageNum());
        splitQuery.setPageSize(Integer.MAX_VALUE);

        List<SplitResultDetail> allDetails = splitResultRepository.findDetailsByConsultantCode(
                consultantCode, storeCode, splitQuery);

        Map<String, ConsultantPerformanceVO> groupedMap = new LinkedHashMap<>();
        for (SplitResultDetail detail : allDetails) {
            String key = buildPerfKey(detail, query.getStatDimension());
            ConsultantPerformanceVO vo = groupedMap.computeIfAbsent(key, k -> initPerfVO(detail, query));
            aggregatePerfVO(vo, detail);
        }

        List<ConsultantPerformanceVO> resultList = new ArrayList<>(groupedMap.values());
        long total = resultList.size();
        int fromIndex = (query.getPageNum() - 1) * query.getPageSize();
        int toIndex = Math.min(fromIndex + query.getPageSize(), resultList.size());
        List<ConsultantPerformanceVO> pagedList = fromIndex >= resultList.size() ? new ArrayList<>()
                : resultList.subList(fromIndex, toIndex);

        return PageResult.of(total, query.getPageNum(), query.getPageSize(), pagedList);
    }

    private List<SplitResultDetail> buildManualDetails(ManualSplitDTO dto, String splitNo) {
        List<SplitResultDetail> details = new ArrayList<>();
        int sortOrder = 1;
        for (ManualSplitDetailDTO item : dto.getDetails()) {
            SplitResultDetail detail = SplitResultDetail.builder()
                    .splitNo(splitNo)
                    .orderCode(dto.getOrderCode())
                    .orderItemId(item.getOrderItemId())
                    .consultantCode(item.getConsultantCode())
                    .consultantName(item.getConsultantName())
                    .consultantType(item.getConsultantType())
                    .storeCode(item.getStoreCode())
                    .storeName(item.getStoreName())
                    .ownershipType(item.getOwnershipType())
                    .ruleCode(item.getRuleCode())
                    .ruleName(item.getRuleName())
                    .splitRatio(item.getSplitRatio())
                    .splitAmount(item.getSplitAmount())
                    .performanceAmount(item.getPerformanceAmount())
                    .baseAmount(item.getBaseAmount())
                    .isCrossStore(item.getIsCrossStore())
                    .performanceStoreCode(item.getPerformanceStoreCode())
                    .performanceStoreName(item.getPerformanceStoreName())
                    .sortOrder(sortOrder++)
                    .remark(item.getRemark())
                    .build();
            details.add(detail);
        }
        return details;
    }

    private SplitResultVO buildSplitResultVO(SplitResult result, List<SplitResultDetail> details, Order order) {
        SplitResultVO vo = splitResultConvert.toSplitResultVO(result);
        if (vo != null) {
            vo.setDetails(splitResultConvert.toSplitResultDetailVOList(details));
            if (order != null) {
                vo.setOrderInfo(convertToOrderSimpleVO(order));
            }
        }
        return vo;
    }

    private OrderSimpleVO convertToOrderSimpleVO(Order order) {
        OrderSimpleVO vo = new OrderSimpleVO();
        vo.setOrderCode(order.getOrderCode());
        vo.setOrderType(order.getOrderType());
        vo.setOrderTypeName(com.medicalaesthetic.common.enums.OrderTypeEnum.getByCode(order.getOrderType()) != null
                ? com.medicalaesthetic.common.enums.OrderTypeEnum.getByCode(order.getOrderType()).getDesc() : "");
        vo.setOrderStatus(order.getOrderStatus());
        vo.setOrderStatusName(com.medicalaesthetic.common.enums.OrderStatusEnum.getByCode(order.getOrderStatus()) != null
                ? com.medicalaesthetic.common.enums.OrderStatusEnum.getByCode(order.getOrderStatus()).getDesc() : "");
        vo.setBrandCode(order.getBrandCode());
        vo.setBrandName(order.getBrandName());
        vo.setStoreCode(order.getStoreCode());
        vo.setStoreName(order.getStoreName());
        vo.setCustomerCode(order.getCustomerCode());
        vo.setCustomerName(order.getCustomerName());
        vo.setCustomerPhone(order.getCustomerPhone());
        vo.setDealTime(order.getDealTime());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setActualAmount(order.getActualAmount());
        vo.setCustomerSource(order.getCustomerSource());
        vo.setIsFirstDeal(order.getIsFirstDeal());
        vo.setIsCrossStore(order.getIsCrossStore());
        vo.setSplitStatus(order.getSplitStatus());
        vo.setSplitStatusName(SplitStatusEnum.getByCode(order.getSplitStatus()) != null
                ? SplitStatusEnum.getByCode(order.getSplitStatus()).getDesc() : "");
        return vo;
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

    private int getNextCalcVersion(String orderCode) {
        List<SplitResult> existing = splitResultRepository.findByOrderCode(orderCode);
        if (existing == null || existing.isEmpty()) {
            return 1;
        }
        return existing.stream()
                .mapToInt(SplitResult::getCalcVersion)
                .max()
                .orElse(0) + 1;
    }

    private String buildPerfKey(SplitResultDetail detail, String dimension) {
        if (dimension == null) dimension = "CONSULTANT";
        return switch (dimension) {
            case "OWNERSHIP" -> detail.getConsultantCode() + "_" + detail.getOwnershipType();
            case "STORE" -> detail.getConsultantCode() + "_" + detail.getStoreCode();
            case "ITEM" -> detail.getConsultantCode() + "_" + (detail.getOrderItemId() != null ? detail.getOrderItemId() : "ALL");
            default -> detail.getConsultantCode();
        };
    }

    private ConsultantPerformanceVO initPerfVO(SplitResultDetail detail, ConsultantPerformanceQueryDTO query) {
        ConsultantPerformanceVO vo = new ConsultantPerformanceVO();
        vo.setConsultantCode(detail.getConsultantCode());
        vo.setConsultantName(detail.getConsultantName());
        vo.setConsultantType(detail.getConsultantType());
        vo.setStoreCode(detail.getStoreCode());
        vo.setStoreName(detail.getStoreName());
        vo.setOwnershipType(detail.getOwnershipType());
        vo.setOrderCount(0);
        vo.setItemCount(0);
        vo.setTotalSplitAmount(BigDecimal.ZERO);
        vo.setTotalPerformanceAmount(BigDecimal.ZERO);
        vo.setTotalBaseAmount(BigDecimal.ZERO);
        vo.setCrossStoreCount(0);
        vo.setCrossStoreAmount(BigDecimal.ZERO);
        vo.setStatTime(LocalDateTime.now());
        return vo;
    }

    private void aggregatePerfVO(ConsultantPerformanceVO vo, SplitResultDetail detail) {
        Set<String> orderCodes = Collections.synchronizedSet(new HashSet<>());
        vo.setOrderCount(vo.getOrderCount() + (orderCodes.add(detail.getOrderCode()) ? 1 : 0));
        vo.setItemCount(vo.getItemCount() + 1);
        vo.setTotalSplitAmount(vo.getTotalSplitAmount().add(
                detail.getSplitAmount() != null ? detail.getSplitAmount() : BigDecimal.ZERO));
        vo.setTotalPerformanceAmount(vo.getTotalPerformanceAmount().add(
                detail.getPerformanceAmount() != null ? detail.getPerformanceAmount() : BigDecimal.ZERO));
        vo.setTotalBaseAmount(vo.getTotalBaseAmount().add(
                detail.getBaseAmount() != null ? detail.getBaseAmount() : BigDecimal.ZERO));
        if (detail.getIsCrossStore() != null && detail.getIsCrossStore() == 1) {
            vo.setCrossStoreCount(vo.getCrossStoreCount() + 1);
            vo.setCrossStoreAmount(vo.getCrossStoreAmount().add(
                    detail.getSplitAmount() != null ? detail.getSplitAmount() : BigDecimal.ZERO));
        }
        if (vo.getTotalBaseAmount().compareTo(BigDecimal.ZERO) > 0) {
            vo.setAvgSplitRatio(vo.getTotalSplitAmount()
                    .divide(vo.getTotalBaseAmount(), 4, RoundingMode.HALF_UP));
        }
    }
}
