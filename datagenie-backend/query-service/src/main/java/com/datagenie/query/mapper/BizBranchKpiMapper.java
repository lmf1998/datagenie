package com.datagenie.query.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 支行KPI数据Mapper
 */
@Mapper
public interface BizBranchKpiMapper {

    @Select("SELECT * FROM biz_branch_kpi ORDER BY deposit_actual DESC")
    List<Map<String, Object>> selectAll();

    @Select("SELECT * FROM biz_branch_kpi WHERE branch_name LIKE '%' || #{branchName} || '%'")
    List<Map<String, Object>> selectByBranchName(String branchName);
}
