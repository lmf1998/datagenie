package com.datagenie.query.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 查询历史实体
 */
@Data
@TableName("biz_query_history")
public class BizQueryHistoryEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("query_text")
    private String queryText;

    @TableField("intent_result")
    private String intentResult;

    @TableField("sql_result")
    private String sqlResult;

    @TableField("status")
    private Integer status;

    @TableField("error_msg")
    private String errorMsg;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
