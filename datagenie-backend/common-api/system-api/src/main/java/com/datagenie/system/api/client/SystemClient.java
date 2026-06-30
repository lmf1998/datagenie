package com.datagenie.system.api.client;

import com.datagenie.common.result.Result;
import com.datagenie.system.api.dto.UserInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 系统服务Feign客户端
 */
@FeignClient(name = "system-service", path = "/api/v1/system")
public interface SystemClient {

    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/users/{userId}")
    Result<UserInfoDTO> getUserById(@PathVariable("userId") Long userId);
}
