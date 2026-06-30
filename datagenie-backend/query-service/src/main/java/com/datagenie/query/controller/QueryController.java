package com.datagenie.query.controller;

import com.datagenie.common.result.Result;
import com.datagenie.query.api.dto.QueryRequestDTO;
import com.datagenie.query.api.dto.QueryResultDTO;
import com.datagenie.query.model.entity.BizIndicatorConfigEntity;
import com.datagenie.query.model.entity.BizQueryHistoryEntity;
import com.datagenie.query.service.QueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 问数接口
 */
@Api(tags = "智能问数")
@RestController
@RequestMapping("/api/v1/query")
@RequiredArgsConstructor
public class QueryController {

    private final QueryService queryService;

    /**
     * 执行自然语言查询
     */
    @ApiOperation("执行自然语言查询")
    @PostMapping("/execute")
    public Result<QueryResultDTO> executeQuery(@RequestBody @Validated QueryRequestDTO requestDTO) {
        return Result.success(queryService.executeQuery(requestDTO));
    }

    /**
     * 查询历史记录
     */
    @ApiOperation("查询历史记录")
    @GetMapping("/history")
    public Result<List<BizQueryHistoryEntity>> getQueryHistory(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {
        return Result.success(queryService.getQueryHistory(userId, limit));
    }

    /**
     * 获取可用指标列表
     */
    @ApiOperation("获取可用指标列表")
    @GetMapping("/indicators")
    public Result<List<BizIndicatorConfigEntity>> getAvailableIndicators() {
        return Result.success(queryService.getAvailableIndicators());
    }
}
