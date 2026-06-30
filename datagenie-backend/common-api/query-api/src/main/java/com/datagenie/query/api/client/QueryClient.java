package com.datagenie.query.api.client;

import com.datagenie.query.api.dto.QueryRequestDTO;
import com.datagenie.query.api.dto.QueryResultDTO;
import com.datagenie.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 问数服务Feign客户端
 */
@FeignClient(name = "query-service", path = "/api/v1/query")
public interface QueryClient {

    /**
     * 执行自然语言查询
     *
     * @param requestDTO 查询请求
     * @return 查询结果
     */
    @PostMapping("/execute")
    Result<QueryResultDTO> executeQuery(@RequestBody @Valid QueryRequestDTO requestDTO);
}
