package com.datagenie.query.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.datagenie.query.api.dto.QueryRequestDTO;
import com.datagenie.query.api.dto.QueryResultDTO;
import com.datagenie.query.mapper.*;
import com.datagenie.query.model.entity.BizIndicatorConfigEntity;
import com.datagenie.query.model.entity.BizQueryHistoryEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 问数核心服务
 * 基于关键词匹配的意图识别和SQL生成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QueryService {

    private final BizIndicatorConfigMapper indicatorConfigMapper;
    private final BizQueryHistoryMapper queryHistoryMapper;
    private final BizCorpDepositMapper corpDepositMapper;
    private final BizCorpLoanMapper corpLoanMapper;
    private final BizBranchKpiMapper branchKpiMapper;

    /**
     * 执行自然语言查询
     *
     * @param requestDTO 查询请求
     * @return 查询结果
     */
    public QueryResultDTO executeQuery(QueryRequestDTO requestDTO) {
        String query = requestDTO.getQuery().trim();
        Long userId = requestDTO.getUserId();
        log.info("收到查询请求: query={}, userId={}", query, userId);

        long startTime = System.currentTimeMillis();
        QueryResultDTO result;
        BizQueryHistoryEntity history = new BizQueryHistoryEntity();
        history.setUserId(userId != null ? userId : 0L);
        history.setQueryText(query);

        try {
            // 1. 意图识别 - 基于关键词匹配
            List<BizIndicatorConfigEntity> matchedIndicators = matchIndicators(query);

            if (matchedIndicators.isEmpty()) {
                // 未匹配到指标
                result = buildUnknownResult(query);
                history.setStatus(0);
                history.setErrorMsg("未识别到有效指标");
            } else {
                // 2. 执行查询
                result = buildResult(query, matchedIndicators);
                history.setStatus(1);
            }

            // 保存意图结果
            history.setIntentResult(JSONUtil.toJsonStr(matchedIndicators.stream()
                    .map(BizIndicatorConfigEntity::getIndicatorCode)
                    .collect(Collectors.toList())));
            history.setSqlResult(JSONUtil.toJsonStr(result));

        } catch (Exception e) {
            log.error("查询执行异常: query={}", query, e);
            result = buildErrorResult(query, e.getMessage());
            history.setStatus(0);
            history.setErrorMsg(e.getMessage());
        }

        // 保存查询历史
        queryHistoryMapper.insert(history);

        long costMs = System.currentTimeMillis() - startTime;
        log.info("查询完成: query={}, cost={}ms", query, costMs);
        return result;
    }

    /**
     * 关键词匹配指标
     */
    private List<BizIndicatorConfigEntity> matchIndicators(String query) {
        List<BizIndicatorConfigEntity> allIndicators = indicatorConfigMapper.selectList(
                new LambdaQueryWrapper<BizIndicatorConfigEntity>()
                        .eq(BizIndicatorConfigEntity::getStatus, 1)
        );

        List<BizIndicatorConfigEntity> matched = new ArrayList<>();
        for (BizIndicatorConfigEntity indicator : allIndicators) {
            if (StrUtil.isBlank(indicator.getKeywords())) {
                continue;
            }
            String[] keywords = indicator.getKeywords().split(",");
            for (String keyword : keywords) {
                if (query.contains(keyword.trim())) {
                    matched.add(indicator);
                    break;
                }
            }
        }
        return matched;
    }

    /**
     * 构建查询结果
     */
    private QueryResultDTO buildResult(String query, List<BizIndicatorConfigEntity> indicators) {
        QueryResultDTO result = new QueryResultDTO();
        result.setQuery(query);
        result.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        // 构建意图信息
        QueryResultDTO.IntentInfo intent = new QueryResultDTO.IntentInfo();
        QueryResultDTO.EntityInfo entity = new QueryResultDTO.EntityInfo();
        entity.setType("indicator");
        entity.setName(indicators.get(0).getIndicatorName());
        intent.setEntity(entity);
        intent.setMatchedMetrics(indicators.stream()
                .map(BizIndicatorConfigEntity::getIndicatorName)
                .collect(Collectors.toList()));
        intent.setTables(new ArrayList<>());
        intent.setOutputFormat(indicators.get(0).getComponentType());
        result.setIntent(intent);

        // 构建SQL和组件信息
        List<QueryResultDTO.SqlInfo> sqls = new ArrayList<>();
        List<QueryResultDTO.ComponentInfo> components = new ArrayList<>();

        for (BizIndicatorConfigEntity indicator : indicators) {
            // 根据指标编码执行对应查询
            Object data = executeIndicatorQuery(indicator.getIndicatorCode(), query);

            QueryResultDTO.SqlInfo sqlInfo = new QueryResultDTO.SqlInfo();
            sqlInfo.setTable(indicator.getIndicatorCode());
            sqlInfo.setSql("关键词匹配: " + indicator.getKeywords());
            sqlInfo.setValid(true);
            sqls.add(sqlInfo);

            QueryResultDTO.ComponentInfo component = new QueryResultDTO.ComponentInfo();
            component.setType(indicator.getComponentType());
            component.setTitle(indicator.getIndicatorName());
            component.setData(data);
            components.add(component);
        }

        result.setSqls(sqls);
        result.setComponents(components);
        return result;
    }

    /**
     * 根据指标编码执行查询
     */
    private Object executeIndicatorQuery(String indicatorCode, String query) {
        switch (indicatorCode) {
            case "corp_deposit_detail":
            case "deposit_ranking":
                return corpDepositMapper.selectAll();

            case "corp_loan_detail":
            case "loan_ranking":
                return corpLoanMapper.selectAll();

            case "branch_kpi_overview":
                return branchKpiMapper.selectAll();

            case "corp_cooperation_overview":
                // 综合合作概览 - 合并存款和贷款
                Map<String, Object> overview = new HashMap<>();
                overview.put("deposit", corpDepositMapper.selectAll());
                overview.put("loan", corpLoanMapper.selectAll());
                return overview;

            default:
                return Collections.emptyList();
        }
    }

    /**
     * 构建未识别结果
     */
    private QueryResultDTO buildUnknownResult(String query) {
        QueryResultDTO result = new QueryResultDTO();
        result.setQuery(query);
        result.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        QueryResultDTO.IntentInfo intent = new QueryResultDTO.IntentInfo();
        QueryResultDTO.EntityInfo entity = new QueryResultDTO.EntityInfo();
        entity.setType("unknown");
        entity.setName("未识别");
        intent.setEntity(entity);
        intent.setMatchedMetrics(Collections.emptyList());
        intent.setOutputFormat("text");
        result.setIntent(intent);

        QueryResultDTO.ComponentInfo component = new QueryResultDTO.ComponentInfo();
        component.setType("text");
        component.setTitle("提示");
        component.setData("抱歉，未能理解您的问题。您可以尝试询问：企业存款、企业贷款、支行经营等指标。");
        result.setComponents(Collections.singletonList(component));
        result.setSqls(Collections.emptyList());
        return result;
    }

    /**
     * 构建错误结果
     */
    private QueryResultDTO buildErrorResult(String query, String errorMsg) {
        QueryResultDTO result = new QueryResultDTO();
        result.setQuery(query);
        result.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        QueryResultDTO.ComponentInfo component = new QueryResultDTO.ComponentInfo();
        component.setType("text");
        component.setTitle("错误");
        component.setData("查询处理异常: " + errorMsg);
        result.setComponents(Collections.singletonList(component));
        result.setSqls(Collections.emptyList());
        return result;
    }

    /**
     * 查询历史记录
     */
    public List<BizQueryHistoryEntity> getQueryHistory(Long userId, Integer limit) {
        LambdaQueryWrapper<BizQueryHistoryEntity> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(BizQueryHistoryEntity::getUserId, userId);
        }
        wrapper.orderByDesc(BizQueryHistoryEntity::getCreateTime);
        wrapper.last("LIMIT " + (limit != null ? limit : 20));
        return queryHistoryMapper.selectList(wrapper);
    }

    /**
     * 获取所有可用指标
     */
    public List<BizIndicatorConfigEntity> getAvailableIndicators() {
        return indicatorConfigMapper.selectList(
                new LambdaQueryWrapper<BizIndicatorConfigEntity>()
                        .eq(BizIndicatorConfigEntity::getStatus, 1)
                        .select(BizIndicatorConfigEntity::getIndicatorCode,
                                BizIndicatorConfigEntity::getIndicatorName,
                                BizIndicatorConfigEntity::getCategory,
                                BizIndicatorConfigEntity::getDescription,
                                BizIndicatorConfigEntity::getComponentType)
        );
    }
}
