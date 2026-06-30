package com.datagenie.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.datagenie.common.constant.global.GlobalConstant;
import com.datagenie.common.exception.BizException;
import com.datagenie.common.result.PageResult;
import com.datagenie.common.result.ResultCode;
import com.datagenie.common.util.PasswordUtils;
import com.datagenie.system.mapper.SysUserMapper;
import com.datagenie.system.mapper.SysUserRoleMapper;
import com.datagenie.system.model.dto.request.ChangePasswordReq;
import com.datagenie.system.model.dto.request.UserQueryReq;
import com.datagenie.system.model.entity.SysUserEntity;
import com.datagenie.system.model.entity.SysUserRoleEntity;
import com.datagenie.system.model.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;

    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    public UserVO getUserById(Long userId) {
        SysUserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }
        return convertToVO(user);
    }

    /**
     * 分页查询用户
     *
     * @param req 查询请求
     * @return 分页结果
     */
    public PageResult<UserVO> pageQuery(UserQueryReq req) {
        Page<SysUserEntity> page = new Page<>(req.getPageIndex(), req.getPageSize());

        LambdaQueryWrapper<SysUserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(req.getUsername())) {
            wrapper.like(SysUserEntity::getUsername, req.getUsername());
        }
        if (req.getStatus() != null) {
            wrapper.eq(SysUserEntity::getStatus, req.getStatus());
        }
        wrapper.orderByDesc(SysUserEntity::getCreateTime);

        Page<SysUserEntity> result = userMapper.selectPage(page, wrapper);

        List<UserVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(), req.getPageIndex(), req.getPageSize());
    }

    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param req 修改密码请求
     */
    public void changePassword(Long userId, ChangePasswordReq req) {
        SysUserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.DATA_NOT_FOUND);
        }

        // 验证原密码
        if (!PasswordUtils.verify(req.getOldPassword(), user.getPasswordHash())) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "原密码错误");
        }

        // 更新密码
        user.setPasswordHash(PasswordUtils.encrypt(req.getNewPassword()));
        userMapper.updateById(user);

        log.info("用户修改密码成功: userId={}", userId);
    }

    /**
     * 转换为VO
     */
    private UserVO convertToVO(SysUserEntity entity) {
        UserVO vo = new UserVO();
        vo.setId(entity.getId());
        vo.setUsername(entity.getUsername());
        vo.setDisplayName(entity.getDisplayName());
        vo.setStatus(entity.getStatus());
        if (entity.getCreateTime() != null) {
            vo.setCreateTime(entity.getCreateTime().format(
                    java.time.format.DateTimeFormatter.ofPattern(GlobalConstant.DATE_TIME_PATTERN)));
        }
        // 查询角色
        List<String> roles = userMapper.selectRoleCodesByUserId(entity.getId());
        vo.setRoles(roles);
        return vo;
    }
}
