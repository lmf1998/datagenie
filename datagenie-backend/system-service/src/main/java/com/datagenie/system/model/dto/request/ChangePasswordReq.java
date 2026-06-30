package com.datagenie.system.model.dto.request;

import com.datagenie.common.constant.framework.SecurityConstant;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 修改密码请求DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordReq {

    /** 原密码 */
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = SecurityConstant.PASSWORD_MIN_LENGTH, message = "新密码至少6位")
    private String newPassword;
}
