package com.datagenie.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.datagenie.system.model.entity.SysRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色Mapper
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRoleEntity> {
}
