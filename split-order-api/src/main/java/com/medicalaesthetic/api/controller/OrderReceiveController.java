package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.domain.dto.OrderReceiveDTO;
import com.medicalaesthetic.domain.entity.Order;
import com.medicalaesthetic.domain.entity.OrderItem;
import com.medicalaesthetic.domain.entity.OrderRole;
import com.medicalaesthetic.service.service.OrderReceiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/order")
@RequiredArgsConstructor
@Tag(name = "成交接收接口")
public class OrderReceiveController {

    private final OrderReceiveService orderReceiveService;

    @PostMapping("/receive")
    @Operation(summary = "接收订单成交数据")
    public Result<String> receiveOrder(@RequestBody @Valid OrderReceiveDTO dto) {
        String orderCode = orderReceiveService.receiveOrder(dto);
        return Result.success(orderCode);
    }

    @GetMapping("/{orderCode}")
    @Operation(summary = "查询订单详情")
    public Result<Order> getOrderDetail(@PathVariable String orderCode) {
        Order order = orderReceiveService.getOrderByCode(orderCode);
        return Result.success(order);
    }

    @GetMapping("/{orderCode}/items")
    @Operation(summary = "查询订单品项")
    public Result<List<OrderItem>> getOrderItems(@PathVariable String orderCode) {
        List<OrderItem> items = orderReceiveService.getOrderItems(orderCode);
        return Result.success(items);
    }

    @GetMapping("/{orderCode}/roles")
    @Operation(summary = "查询订单角色")
    public Result<List<OrderRole>> getOrderRoles(@PathVariable String orderCode) {
        List<OrderRole> roles = orderReceiveService.getOrderRoles(orderCode);
        return Result.success(roles);
    }
}
