package com.datagenie.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.datagenie.system.model.entity.SysUserRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRoleEntity> {
}
