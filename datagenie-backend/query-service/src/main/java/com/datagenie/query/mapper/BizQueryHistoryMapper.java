package com.datagenie.query.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.datagenie.query.model.entity.BizQueryHistoryEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询历史Mapper
 */
@Mapper
public interface BizQueryHistoryMapper extends BaseMapper<BizQueryHistoryEntity> {
}
