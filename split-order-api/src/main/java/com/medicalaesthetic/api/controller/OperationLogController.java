package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.common.vo.PageResult;
import com.medicalaesthetic.domain.dto.OperationLogQueryDTO;
import com.medicalaesthetic.domain.vo.OperationLogVO;
import com.medicalaesthetic.service.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/log")
@RequiredArgsConstructor
@Tag(name = "日志追踪接口")
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping("/page")
    @Operation(summary = "分页查询操作日志")
    public Result<PageResult<OperationLogVO>> pageQuery(@Valid OperationLogQueryDTO query) {
        PageResult<OperationLogVO> page = operationLogService.pageQuery(query);
        return Result.success(page);
    }

    @GetMapping("/trace/{traceId}")
    @Operation(summary = "按链路ID查询日志")
    public Result<List<OperationLogVO>> findByTraceId(@PathVariable String traceId) {
        List<OperationLogVO> result = operationLogService.findByTraceId(traceId);
        return Result.success(result);
    }
}
