package com.datagenie.system.service;

import com.datagenie.common.exception.BizException;
import com.datagenie.common.result.ResultCode;
import com.datagenie.common.util.PasswordUtils;
import com.datagenie.common.util.TokenUtils;
import com.datagenie.system.mapper.SysUserMapper;
import com.datagenie.system.model.dto.request.LoginReq;
import com.datagenie.system.model.entity.SysUserEntity;
import com.datagenie.system.model.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 认证服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;

    /**
     * 用户登录
     *
     * @param req 登录请求
     * @return 登录信息
     */
    public LoginVO login(LoginReq req) {
        // 查询用户
        SysUserEntity user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserEntity>()
                        .eq(SysUserEntity::getUsername, req.getUsername())
        );
        if (user == null) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "用户名或密码错误");
        }

        // 检查状态
        if (user.getStatus() != 1) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "账号已被禁用或锁定");
        }

        // 验证密码
        if (!PasswordUtils.verify(req.getPassword(), user.getPasswordHash())) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "用户名或密码错误");
        }

        // 查询角色
        List<String> roles = userMapper.selectRoleCodesByUserId(user.getId());

        // 生成Token
        String token = TokenUtils.generateToken(user.getId(), user.getUsername());

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setDisplayName(user.getDisplayName());
        vo.setRoles(roles);
        return vo;
    }
}
