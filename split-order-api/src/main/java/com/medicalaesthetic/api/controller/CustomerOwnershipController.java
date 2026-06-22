package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.domain.entity.Consultant;
import com.medicalaesthetic.domain.entity.Customer;
import com.medicalaesthetic.domain.entity.CustomerOwnership;
import com.medicalaesthetic.service.service.CustomerOwnershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
@Tag(name = "顾客归属接口")
public class CustomerOwnershipController {

    private final CustomerOwnershipService customerOwnershipService;

    @GetMapping("/{customerCode}")
    @Operation(summary = "查询顾客信息")
    public Result<Customer> getCustomerDetail(@PathVariable String customerCode) {
        Customer customer = customerOwnershipService.getCustomerByCode(customerCode);
        return Result.success(customer);
    }

    @GetMapping("/{customerCode}/ownership")
    @Operation(summary = "查询顾客归属列表")
    public Result<List<CustomerOwnership>> getCustomerOwnerships(
            @PathVariable String customerCode,
            @RequestParam(required = false) Integer ownershipType) {
        List<CustomerOwnership> ownerships = customerOwnershipService.getCustomerOwnerships(customerCode, ownershipType);
        return Result.success(ownerships);
    }

    @GetMapping("/{customerCode}/ownership/history")
    @Operation(summary = "查询归属历史")
    public Result<List<CustomerOwnership>> getOwnershipHistory(@PathVariable String customerCode) {
        List<CustomerOwnership> history = customerOwnershipService.getOwnershipHistory(customerCode);
        return Result.success(history);
    }

    @PostMapping("/{customerCode}/ownership")
    @Operation(summary = "设置顾客归属")
    public Result<CustomerOwnership> setCustomerOwnership(
            @PathVariable String customerCode,
            @RequestParam Integer ownershipType,
            @RequestParam String consultantCode,
            @RequestParam(required = false) Integer priority,
            @RequestParam(required = false) String relatedOrderCode,
            @RequestParam String operatorCode,
            @RequestParam String operatorName) {
        CustomerOwnership ownership = customerOwnershipService.setCustomerOwnership(
                customerCode, ownershipType, consultantCode, priority, relatedOrderCode, operatorCode, operatorName);
        return Result.success(ownership);
    }

    @DeleteMapping("/{customerCode}/ownership")
    @Operation(summary = "移除顾客归属")
    public Result<Void> removeCustomerOwnership(
            @PathVariable String customerCode,
            @RequestParam Integer ownershipType,
            @RequestParam String consultantCode,
            @RequestParam String operatorCode,
            @RequestParam String operatorName) {
        customerOwnershipService.removeCustomerOwnership(customerCode, ownershipType, consultantCode, operatorCode, operatorName);
        return Result.success();
    }

    @GetMapping("/consultant/{consultantCode}")
    @Operation(summary = "查询咨询师详情")
    public Result<Consultant> getConsultantDetail(@PathVariable String consultantCode) {
        Consultant consultant = customerOwnershipService.getConsultantByCode(consultantCode);
        return Result.success(consultant);
    }

    @GetMapping("/consultants")
    @Operation(summary = "按类型查询咨询师列表")
    public Result<List<Consultant>> getConsultants(
            @RequestParam(required = false) Integer consultantType,
            @RequestParam(required = false) String storeCode) {
        List<Consultant> consultants = customerOwnershipService.getConsultantsByType(consultantType, storeCode);
        return Result.success(consultants);
    }
}
