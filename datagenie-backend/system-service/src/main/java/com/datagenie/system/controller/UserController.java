package com.datagenie.system.controller;

import com.datagenie.common.result.PageResult;
import com.datagenie.common.result.Result;
import com.datagenie.system.model.dto.request.ChangePasswordReq;
import com.datagenie.system.model.dto.request.UserQueryReq;
import com.datagenie.system.model.vo.UserVO;
import com.datagenie.system.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/v1/system/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据ID查询用户
     */
    @ApiOperation("根据ID查询用户")
    @GetMapping("/{userId}")
    public Result<UserVO> getUserById(@PathVariable Long userId) {
        return Result.success(userService.getUserById(userId));
    }

    /**
     * 分页查询用户
     */
    @ApiOperation("分页查询用户")
    @GetMapping("/page")
    public Result<PageResult<UserVO>> pageQuery(@Validated UserQueryReq req) {
        return Result.success(userService.pageQuery(req));
    }

    /**
     * 修改密码
     */
    @ApiOperation("修改密码")
    @PutMapping("/{userId}/password")
    public Result<Void> changePassword(@PathVariable Long userId,
                                       @RequestBody @Validated ChangePasswordReq req) {
        userService.changePassword(userId, req);
        return Result.success();
    }
}
