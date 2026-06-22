package com.medicalaesthetic.api.controller;

import com.medicalaesthetic.common.result.Result;
import com.medicalaesthetic.domain.dto.AppealProcessDTO;
import com.medicalaesthetic.domain.dto.AppealStatusQueryDTO;
import com.medicalaesthetic.domain.dto.AppealSubmitDTO;
import com.medicalaesthetic.domain.vo.AppealVO;
import com.medicalaesthetic.service.service.AppealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/appeal")
@RequiredArgsConstructor
@Tag(name = "申诉处理接口")
public class AppealController {

    private final AppealService appealService;

    @PostMapping("/submit")
    @Operation(summary = "提交申诉")
    public Result<AppealVO> submitAppeal(@RequestBody @Valid AppealSubmitDTO dto) {
        AppealVO result = appealService.submitAppeal(dto);
        return Result.success(result);
    }

    @PostMapping("/process")
    @Operation(summary = "申诉处理")
    public Result<AppealVO> processAppeal(@RequestBody @Valid AppealProcessDTO dto) {
        AppealVO result = appealService.processAppeal(dto);
        return Result.success(result);
    }

    @GetMapping("/{appealNo}")
    @Operation(summary = "查询申诉详情")
    public Result<AppealVO> getAppealDetail(@PathVariable String appealNo) {
        AppealVO result = appealService.getAppealDetail(appealNo);
        return Result.success(result);
    }

    @GetMapping("/list/appellant")
    @Operation(summary = "咨询师查询本人申诉列表")
    public Result<List<AppealVO>> queryAppealsByAppellant(
            @RequestParam String appellantCode,
            @Valid AppealStatusQueryDTO query) {
        List<AppealVO> result = appealService.queryAppealsByAppellant(appellantCode, query);
        return Result.success(result);
    }
}
