package com.datagenie.query.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 查询结果DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 意图信息 */
    private IntentInfo intent;

    /** SQL信息列表 */
    private List<SqlInfo> sqls;

    /** 可视化组件列表 */
    private List<ComponentInfo> components;

    /** 原始查询内容 */
    private String query;

    /** 时间戳 */
    private String timestamp;

    /**
     * 意图信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IntentInfo implements Serializable {
        /** 实体信息 */
        private EntityInfo entity;
        /** 匹配的指标 */
        private List<String> matchedMetrics;
        /** 涉及的表 */
        private List<String> tables;
        /** 输出格式 */
        private String outputFormat;
    }

    /**
     * 实体信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EntityInfo implements Serializable {
        /** 实体类型 */
        private String type;
        /** 实体名称 */
        private String name;
    }

    /**
     * SQL信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SqlInfo implements Serializable {
        /** 表名 */
        private String table;
        /** SQL语句 */
        private String sql;
        /** 是否有效 */
        private Boolean valid;
    }

    /**
     * 组件信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComponentInfo implements Serializable {
        /** 组件类型 */
        private String type;
        /** 组件标题 */
        private String title;
        /** 组件数据 */
        private Object data;
    }
}
