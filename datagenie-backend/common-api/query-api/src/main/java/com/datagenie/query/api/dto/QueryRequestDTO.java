package com.datagenie.query.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 查询请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 查询内容 */
    @NotBlank(message = "查询内容不能为空")
    private String query;

    /** 查询用户ID */
    private Long userId;
}
