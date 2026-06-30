package com.datagenie.common.constant.global;

/**
 * 全局基础常量
 */
public class GlobalConstant {

    /** 默认页码 */
    public static final Integer DEFAULT_PAGE_INDEX = 1;

    /** 默认每页大小 */
    public static final Integer DEFAULT_PAGE_SIZE = 10;

    /** 最大每页大小 */
    public static final Integer MAX_PAGE_SIZE = 100;

    /** UTF-8编码 */
    public static final String UTF_8 = "UTF-8";

    /** 超时时间（毫秒） */
    public static final Integer DEFAULT_TIMEOUT_MS = 30000;

    /** 日期时间格式 */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private GlobalConstant() {
    }
}
