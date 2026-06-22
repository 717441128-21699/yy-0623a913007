package com.medicalaesthetic.service.service;

import com.medicalaesthetic.common.constant.SplitConstants;
import com.medicalaesthetic.common.enums.SplitStatusEnum;
import com.medicalaesthetic.common.exception.BusinessException;
import com.medicalaesthetic.common.result.ResultCode;
import com.medicalaesthetic.common.util.NoGenerator;
import com.medicalaesthetic.domain.dto.OrderItemDTO;
import com.medicalaesthetic.domain.dto.OrderReceiveDTO;
import com.medicalaesthetic.domain.dto.OrderRoleDTO;
import com.medicalaesthetic.domain.entity.Order;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.OrderRole;
import com.medicalaesthetic.infrastructure.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderReceiveService {

    private final OrderRepository orderRepository;
    private final RedissonClient redissonClient;
    private final OperationLogService operationLogService;

    @Transactional(rollbackFor = Exception.class)
    public String receiveOrder(OrderReceiveDTO dto) {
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

            Optional<Order> existingOpt = orderRepository.findByOrderCode(orderCode);
            if (existingOpt.isPresent()) {
                log.info("订单[{}]已存在，进行更新处理", orderCode);
                updateOrder(dto, existingOpt.get());
            } else {
                log.info("订单[{}]为新订单，进行保存处理", orderCode);
                saveOrder(dto);
            }

            if (isNeedRecalculate(dto)) {
                triggerSplitRecalculate(orderCode, dto);
            }

            operationLogService.logOperation(traceId, "ORDER", orderCode,
                    existingOpt.isPresent() ? "UPDATE" : "CREATE",
                    existingOpt.isPresent() ? "订单更新" : "订单接收",
                    dto.getCashierCode(), dto.getCashierName(), 2,
                    System.currentTimeMillis() - startTime, 1, null);

            return orderCode;

        } catch (BusinessException e) {
            operationLogService.logOperation(traceId, "ORDER", orderCode,
                    "CREATE", "订单接收失败",
                    dto.getCashierCode(), dto.getCashierName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("订单接收异常, orderCode:{}, error:{}", orderCode, e.getMessage(), e);
            operationLogService.logOperation(traceId, "ORDER", orderCode,
                    "CREATE", "订单接收异常",
                    dto.getCashierCode(), dto.getCashierName(), 2,
                    System.currentTimeMillis() - startTime, 0, e.getMessage());
            throw new BusinessException(ResultCode.SYSTEM_ERROR, e.getMessage());
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void saveOrder(OrderReceiveDTO dto) {
        Order order = convertToOrderEntity(dto);
        List<OrderItem> items = convertToOrderItemEntities(dto.getItems());
        List<OrderRole> roles = convertToOrderRoleEntities(dto.getRoles());

        boolean isFirstDeal = checkIsFirstDeal(dto);
        order.setIsFirstDeal(isFirstDeal ? 1 : 0);

        boolean isCrossStore = checkIsCrossStore(dto);
        order.setIsCrossStore(isCrossStore ? 1 : 0);

        orderRepository.saveOrderWithDetails(order, items, roles);
        log.info("订单保存成功, orderCode:{}, items:{}, roles:{}",
                order.getOrderCode(), items.size(), roles.size());
    }

    private void updateOrder(OrderReceiveDTO dto, Order existingOrder) {
        Order order = convertToOrderEntity(dto);
        order.setId(existingOrder.getId());
        order.setSplitStatus(existingOrder.getSplitStatus());
        order.setSplitBatchNo(existingOrder.getSplitBatchNo());
        order.setSyncFinanceStatus(existingOrder.getSyncFinanceStatus());

        orderRepository.saveOrderWithDetails(order,
                convertToOrderItemEntities(dto.getItems()),
                convertToOrderRoleEntities(dto.getRoles()));

        orderRepository.updateSplitStatus(order.getOrderCode(),
                SplitStatusEnum.PENDING.getCode(), null);

        log.info("订单更新成功, orderCode:{}", order.getOrderCode());
    }

    private Order convertToOrderEntity(OrderReceiveDTO dto) {
        return Order.builder()
                .orderCode(dto.getOrderCode())
                .originalOrderCode(dto.getOriginalOrderCode())
                .orderType(dto.getOrderType())
                .orderStatus(dto.getOrderStatus())
                .brandCode(dto.getBrandCode())
                .brandName(dto.getBrandName())
                .storeCode(dto.getStoreCode())
                .storeName(dto.getStoreName())
                .customerCode(dto.getCustomerCode())
                .customerName(dto.getCustomerName())
                .customerPhone(dto.getCustomerPhone())
                .dealTime(dto.getDealTime())
                .totalAmount(dto.getTotalAmount())
                .discountAmount(dto.getDiscountAmount())
                .actualAmount(dto.getActualAmount())
                .paymentMethod(dto.getPaymentMethod())
                .payTime(dto.getPayTime())
                .customerSource(dto.getCustomerSource())
                .sourceChannel(dto.getSourceChannel())
                .cashierCode(dto.getCashierCode())
                .cashierName(dto.getCashierName())
                .splitStatus(SplitStatusEnum.PENDING.getCode())
                .splitBatchNo(dto.getBatchNo())
                .remark(dto.getRemark())
                .build();
    }

    private List<OrderItem> convertToOrderItemEntities(List<OrderItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        List<OrderItem> result = new ArrayList<>();
        for (OrderItemDTO dto : items) {
            result.add(OrderItem.builder()
                    .itemCode(dto.getItemCode())
                    .itemName(dto.getItemName())
                    .itemCategory(dto.getItemCategory())
                    .itemType(dto.getItemType())
                    .quantity(dto.getQuantity())
                    .unitPrice(dto.getUnitPrice())
                    .originalAmount(dto.getOriginalAmount())
                    .discountAmount(dto.getDiscountAmount())
                    .actualAmount(dto.getActualAmount())
                    .cardDeductAmount(dto.getCardDeductAmount())
                    .performDoctorCode(dto.getPerformDoctorCode())
                    .performDoctorName(dto.getPerformDoctorName())
                    .appointTime(dto.getAppointTime())
                    .remark(dto.getRemark())
                    .build());
        }
        return result;
    }

    private List<OrderRole> convertToOrderRoleEntities(List<OrderRoleDTO> roles) {
        if (roles == null || roles.isEmpty()) {
            return new ArrayList<>();
        }
        List<OrderRole> result = new ArrayList<>();
        for (OrderRoleDTO dto : roles) {
            result.add(OrderRole.builder()
                    .roleType(dto.getRoleType())
                    .consultantCode(dto.getConsultantCode())
                    .consultantName(dto.getConsultantName())
                    .storeCode(dto.getStoreCode())
                    .storeName(dto.getStoreName())
                    .involvementDegree(dto.getInvolvementDegree())
                    .roleSource(dto.getRoleSource())
                    .remark(dto.getRemark())
                    .build());
        }
        return result;
    }

    private boolean checkIsFirstDeal(OrderReceiveDTO dto) {
        return dto.getCustomerCode() != null
                && dto.getCustomerCode().startsWith("NEW_");
    }

    private boolean checkIsCrossStore(OrderReceiveDTO dto) {
        if (dto.getRoles() == null) {
            return false;
        }
        return dto.getRoles().stream()
                .anyMatch(r -> r.getStoreCode() != null
                        && !r.getStoreCode().equals(dto.getStoreCode()));
    }

    private boolean isNeedRecalculate(OrderReceiveDTO dto) {
        Integer orderType = dto.getOrderType();
        if (orderType == null) {
            return false;
        }
        return orderType == 2 || orderType == 3 || orderType == 4;
    }

    private void triggerSplitRecalculate(String orderCode, OrderReceiveDTO dto) {
        log.info("订单[{}]为退单/改单/补款类型，触发重算标记", orderCode);
        orderRepository.updateSplitStatus(orderCode, SplitStatusEnum.PENDING.getCode(),
                dto.getBatchNo());
    }

    public Order getOrderByCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new BusinessException(ResultCode.ORDER_NOT_FOUND));
    }

    public List<OrderItem> getOrderItems(String orderCode) {
        return orderRepository.findItemsByOrderCode(orderCode);
    }

    public List<OrderRole> getOrderRoles(String orderCode) {
        return orderRepository.findRolesByOrderCode(orderCode);
    }
}
