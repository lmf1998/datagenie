package com.datagenie.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 数据列表 */
    private List<T> records;

    /** 总记录数 */
    private Long total;

    /** 当前页码 */
    private Integer pageIndex;

    /** 每页大小 */
    private Integer pageSize;

    public PageResult() {
    }

    public PageResult(List<T> records, Long total, Integer pageIndex, Integer pageSize) {
        this.records = records;
        this.total = total;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }
}
