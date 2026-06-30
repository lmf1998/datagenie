package com.datagenie.system.model.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 用户查询请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserQueryReq {

    /** 页码 */
    @NotNull(message = "页码不能为空")
    private Integer pageIndex;

    /** 每页大小 */
    @NotNull(message = "每页大小不能为空")
    private Integer pageSize;

    /** 用户名（模糊查询） */
    private String username;

    /** 状态 */
    private Integer status;
}
