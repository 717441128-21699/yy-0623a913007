package com.medicalaesthetic.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medicalaesthetic.domain.entity.Order;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.OrderRole;
import com.medicalaesthetic.infrastructure.mapper.OrderItemMapper;
import com.medicalaesthetic.infrastructure.mapper.OrderMapper;
import com.medicalaesthetic.infrastructure.mapper.OrderRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderRoleMapper orderRoleMapper;

    @Transactional(rollbackFor = Exception.class)
    public void saveOrderWithDetails(Order order, List<OrderItem> items, List<OrderRole> roles) {
        orderMapper.insert(order);
        if (items != null && !items.isEmpty()) {
            items.forEach(item -> item.setOrderCode(order.getOrderCode()));
            items.forEach(orderItemMapper::insert);
        }
        if (roles != null && !roles.isEmpty()) {
            roles.forEach(role -> role.setOrderCode(order.getOrderCode()));
            roles.forEach(orderRoleMapper::insert);
        }
    }

    public Optional<Order> findByOrderCode(String orderCode) {
        Order order = orderMapper.selectOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderCode, orderCode)
        );
        return Optional.ofNullable(order);
    }

    public List<OrderItem> findItemsByOrderCode(String orderCode) {
        return orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderCode, orderCode)
        );
    }

    public List<OrderRole> findRolesByOrderCode(String orderCode) {
        return orderRoleMapper.selectList(
                new LambdaQueryWrapper<OrderRole>().eq(OrderRole::getOrderCode, orderCode)
        );
    }

    public void updateSplitStatus(String orderCode, Integer splitStatus, String splitBatchNo) {
        Order order = new Order();
        order.setSplitStatus(splitStatus);
        order.setSplitBatchNo(splitBatchNo);
        orderMapper.update(order,
                new LambdaQueryWrapper<Order>().eq(Order::getOrderCode, orderCode));
    }

    public void updateSyncFinanceStatus(String orderCode, Integer syncStatus, LocalDateTime syncTime) {
        Order order = new Order();
        order.setSyncFinanceStatus(syncStatus);
        order.setSyncFinanceTime(syncTime);
        orderMapper.update(order,
                new LambdaQueryWrapper<Order>().eq(Order::getOrderCode, orderCode));
    }

    public List<Order> findPendingSplitOrders(String brandCode, String storeCode,
                                               LocalDateTime startTime, LocalDateTime endTime,
                                               int limit) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Order::getSplitStatus, 0, 4)
                .in(Order::getOrderStatus, 2, 3)
                .ge(Order::getDealTime, startTime)
                .le(Order::getDealTime, endTime);
        if (brandCode != null && !brandCode.isEmpty()) {
            wrapper.eq(Order::getBrandCode, brandCode);
        }
        if (storeCode != null && !storeCode.isEmpty()) {
            wrapper.eq(Order::getStoreCode, storeCode);
        }
        wrapper.orderByAsc(Order::getDealTime);
        wrapper.last("LIMIT " + limit);
        return orderMapper.selectList(wrapper);
    }

    public List<Order> findOrdersByOriginalCode(String originalOrderCode) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getOriginalOrderCode, originalOrderCode)
        );
    }

    public List<Order> findOrdersByBatchNo(String splitBatchNo) {
        return orderMapper.selectList(
                new LambdaQueryWrapper<Order>().eq(Order::getSplitBatchNo, splitBatchNo)
        );
    }
}
