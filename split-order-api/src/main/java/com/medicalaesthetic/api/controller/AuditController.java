package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.domain.dto.AuditProcessDTO;
import com.medicalaesthetic.domain.dto.AuditSubmitDTO;
import com.medicalaesthetic.domain.vo.AuditRecordVO;
import com.medicalaesthetic.service.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
@Tag(name = "审核流转接口")
public class AuditController {

    private final AuditService auditService;

    @PostMapping("/submit")
    @Operation(summary = "提交审核")
    public Result<AuditRecordVO> submitAudit(@RequestBody @Valid AuditSubmitDTO dto) {
        AuditRecordVO result = auditService.submitAudit(dto);
        return Result.success(result);
    }

    @PostMapping("/process")
    @Operation(summary = "审核处理")
    public Result<AuditRecordVO> processAudit(@RequestBody @Valid AuditProcessDTO dto) {
        AuditRecordVO result = auditService.processAudit(dto);
        return Result.success(result);
    }

    @GetMapping("/{auditNo}")
    @Operation(summary = "查询审核详情")
    public Result<AuditRecordVO> getAuditDetail(@PathVariable String auditNo) {
        AuditRecordVO result = auditService.getAuditDetail(auditNo);
        return Result.success(result);
    }

    @GetMapping("/history")
    @Operation(summary = "查询审核历史")
    public Result<List<AuditRecordVO>> getAuditHistory(
            @RequestParam Integer bizType,
            @RequestParam String bizNo) {
        List<AuditRecordVO> result = auditService.getAuditHistory(bizType, bizNo);
        return Result.success(result);
    }
}
