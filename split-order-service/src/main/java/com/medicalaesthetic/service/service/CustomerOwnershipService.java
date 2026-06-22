package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.constant.SplitConstants;
import com.medicalaesthetic.common.enums.OwnershipTypeEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.entity.Consultant;
import com.medicalaesthetic.domain.entity.Customer;
import com.medicalaesthetic.domain.entity.CustomerOwnership;
import com.medicalaesthetic.infrastructure.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerOwnershipService {

    private final CustomerRepository customerRepository;
    private final OperationLogService operationLogService;
    private final RedissonClient redissonClient;

    public Customer getCustomerByCode(String customerCode) {
        return customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new BusinessException(ResultCode.CUSTOMER_NOT_FOUND));
    }

    public List<CustomerOwnership> getCustomerOwnerships(String customerCode, Integer ownershipType) {
        Customer customer = customerRepository.findByCustomerCode(customerCode)
                .orElseThrow(() -> new BusinessException(ResultCode.CUSTOMER_NOT_FOUND));

        LocalDateTime now = LocalDateTime.now();
        if (ownershipType != null) {
            return customerRepository.findOwnershipsByType(customerCode, ownershipType, now);
        }
        return customerRepository.findActiveOwnerships(customerCode, now);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerOwnership setCustomerOwnership(String customerCode, Integer ownershipType,
                                                   String consultantCode, Integer priority,
                                                   String relatedOrderCode, String operatorCode,
                                                   String operatorName) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        String lockKey = SplitConstants.LOCK_CUSTOMER_PREFIX + customerCode;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            Customer customer = customerRepository.findByCustomerCode(customerCode)
                    .orElseThrow(() -> new BusinessException(ResultCode.CUSTOMER_NOT_FOUND));

            Optional<Consultant> consultantOpt = customerRepository.findConsultantByCode(consultantCode);
            if (consultantOpt.isEmpty()) {
                throw new BusinessException(ResultCode.CONSULTANT_NOT_FOUND);
            }
            Consultant consultant = consultantOpt.get();

            customerRepository.expireOldOwnerships(customerCode, ownershipType, LocalDateTime.now());

            CustomerOwnership ownership = CustomerOwnership.builder()
                    .customerCode(customerCode)
                    .ownershipType(ownershipType)
                    .consultantCode(consultantCode)
                    .consultantName(consultant.getConsultantName())
                    .storeCode(consultant.getStoreCode())
                    .storeName(consultant.getStoreName())
                    .effectiveStartTime(LocalDateTime.now())
                    .isCurrent(1)
                    .priority(priority != null ? priority : 0)
                    .relatedOrderCode(relatedOrderCode)
                    .build();

            customerRepository.saveOwnership(ownership);

            if (OwnershipTypeEnum.FIRST_CONSULT.getCode().equals(ownershipType)) {
                customer.setFirstConsultantCode(consultantCode);
                if (customer.getFirstConsultTime() == null) {
                    customer.setFirstConsultTime(LocalDateTime.now());
                }
                customerRepository.saveOrUpdateCustomer(customer);
            }

            operationLogService.logOperation(traceId, "CUSTOMER", customerCode,
                    "UPDATE", "设置顾客归属:" + getOwnershipTypeName(ownershipType)
                            + " -> " + consultant.getConsultantName(),
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return ownership;

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "CUSTOMER", customerCode,
                    "UPDATE", "设置顾客归属失败",
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeCustomerOwnership(String customerCode, Integer ownershipType,
                                        String consultantCode, String operatorCode,
                                        String operatorName) {
        long startTime = System.currentTimeMillis();
        String traceId = NoGenerator.genTraceId();

        String lockKey = SplitConstants.LOCK_CUSTOMER_PREFIX + customerCode;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (!lock.tryLock(SplitConstants.DEFAULT_LOCK_WAIT_TIME,
                    SplitConstants.DEFAULT_LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                throw new BusinessException(ResultCode.LOCK_ACQUIRE_FAIL);
            }

            customerRepository.expireOldOwnerships(customerCode, ownershipType, LocalDateTime.now());

            operationLogService.logOperation(traceId, "CUSTOMER", customerCode,
                    "UPDATE", "移除顾客归属:" + getOwnershipTypeName(ownershipType)
                            + " -> " + consultantCode,
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 1, null);

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "CUSTOMER", customerCode,
                    "UPDATE", "移除顾客归属失败",
                    operatorCode, operatorName, 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    public List<Consultant> getConsultantsByType(Integer consultantType, String storeCode) {
        return customerRepository.findConsultantsByType(consultantType, storeCode);
    }

    public Consultant getConsultantByCode(String consultantCode) {
        return customerRepository.findConsultantByCode(consultantCode)
                .orElseThrow(() -> new BusinessException(ResultCode.CONSULTANT_NOT_FOUND));
    }

    public List<Consultant> getConsultantsByStore(String storeCode) {
        return customerRepository.findConsultantsByStore(storeCode);
    }

    public void syncCustomerFromCRM(String customerCode, String traceId) {
        log.info("从CRM同步顾客信息, customerCode:{}", customerCode);
    }

    public void syncConsultantFromHR(String consultantCode, String traceId) {
        log.info("从HR系统同步咨询师信息, consultantCode:{}", consultantCode);
    }

    private String getOwnershipTypeName(Integer ownershipType) {
        OwnershipTypeEnum e = OwnershipTypeEnum.getByCode(ownershipType);
        return e != null ? e.getDesc() : "未知";
    }

    public List<CustomerOwnership> getOwnershipHistory(String customerCode) {
        LocalDateTime now = LocalDateTime.now();
        List<CustomerOwnership> all = new ArrayList<>();
        for (OwnershipTypeEnum type : OwnershipTypeEnum.values()) {
            all.addAll(customerRepository.findOwnershipsByType(
                    customerCode, type.getCode(), now));
        }
        return all;
    }
}
