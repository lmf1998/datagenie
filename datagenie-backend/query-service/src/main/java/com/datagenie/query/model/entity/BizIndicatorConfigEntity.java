package com.datagenie.query.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 指标配置实体
 */
@Data
@TableName("biz_indicator_config")
public class BizIndicatorConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("indicator_code")
    private String indicatorCode;

    @TableField("indicator_name")
    private String indicatorName;

    @TableField("category")
    private String category;

    @TableField("description")
    private String description;

    @TableField("sql_template")
    private String sqlTemplate;

    @TableField("component_type")
    private String componentType;

    @TableField("keywords")
    private String keywords;

    @TableField("status")
    private Integer status;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private String createBy;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
