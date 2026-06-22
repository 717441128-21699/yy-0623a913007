package com.medicalaesthetic.api.schedule;

import com.medicalaesthetic.common.enums.BatchTypeEnum;
import com.medicalaesthetic.service.service.FinanceSyncService;
import com.medicalaesthetic.service.service.SplitCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class SplitOrderScheduleTask {

    private final SplitCalculationService splitCalculationService;
    private final FinanceSyncService financeSyncService;

    @Scheduled(cron = "0 0/30 * * * ?")
    public void dailySplitTask() {
        log.info("开始执行定时拆单任务");
        try {
            LocalDateTime startTime = LocalDateTime.now().minusHours(2);
            LocalDateTime endTime = LocalDateTime.now();
            splitCalculationService.batchCalculate(
                    null, null,
                    startTime, endTime,
                    500,
                    BatchTypeEnum.DAILY_SPLIT.getCode(),
                    null, null
            );
            log.info("定时拆单任务执行完成");
        } catch (Exception e) {
            log.error("定时拆单任务执行异常: {}", e.getMessage(), e);
        }
    }

    @Scheduled(cron = "0 0/10 * * * ?")
    public void financeSyncTask() {
        log.debug("开始执行财务同步任务");
        try {
            financeSyncService.processPendingSyncs();
        } catch (Exception e) {
            log.error("财务同步任务执行异常: {}", e.getMessage(), e);
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyRecalcTask() {
        log.info("开始执行凌晨重算任务（处理前日遗漏订单）");
        try {
            LocalDateTime startTime = LocalDateTime.now().minusDays(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endTime = LocalDateTime.now().minusDays(1).withHour(23).withMinute(59).withSecond(59);
            splitCalculationService.batchCalculate(
                    null, null,
                    startTime, endTime,
                    2000,
                    BatchTypeEnum.RECALCULATE.getCode(),
                    null, null
            );
            log.info("凌晨重算任务执行完成");
        } catch (Exception e) {
            log.error("凌晨重算任务执行异常: {}", e.getMessage(), e);
        }
    }
}
