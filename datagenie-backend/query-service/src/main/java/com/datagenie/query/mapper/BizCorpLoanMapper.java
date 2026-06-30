package com.datagenie.query.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 企业贷款数据Mapper
 */
@Mapper
public interface BizCorpLoanMapper {

    @Select("SELECT * FROM biz_corp_loan ORDER BY loan_balance DESC")
    List<Map<String, Object>> selectAll();

    @Select("SELECT * FROM biz_corp_loan WHERE corp_name LIKE '%' || #{corpName} || '%' ORDER BY loan_balance DESC")
    List<Map<String, Object>> selectByCorpName(String corpName);

    @Select("SELECT corp_name, loan_balance, credit_limit, usage_rate FROM biz_corp_loan ORDER BY loan_balance DESC LIMIT #{limit}")
    List<Map<String, Object>> selectRanking(int limit);
}
