package com.datagenie.query.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 企业存款数据Mapper
 */
@Mapper
public interface BizCorpDepositMapper {

    /**
     * 查询所有企业存款数据
     */
    @Select("SELECT * FROM biz_corp_deposit ORDER BY balance DESC")
    List<Map<String, Object>> selectAll();

    /**
     * 根据企业名称模糊查询
     */
    @Select("SELECT * FROM biz_corp_deposit WHERE corp_name LIKE '%' || #{corpName} || '%' ORDER BY balance DESC")
    List<Map<String, Object>> selectByCorpName(String corpName);

    /**
     * 查询存款排名
     */
    @Select("SELECT corp_name, balance, daily_avg FROM biz_corp_deposit ORDER BY balance DESC LIMIT #{limit}")
    List<Map<String, Object>> selectRanking(int limit);
}
