package com.datagenie.system.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * 用户信息VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 显示名称 */
    private String displayName;

    /** 状态 */
    private Integer status;

    /** 角色列表 */
    private List<String> roles;

    /** 创建时间 */
    private String createTime;
}
