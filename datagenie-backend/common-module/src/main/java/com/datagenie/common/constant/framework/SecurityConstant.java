package com.datagenie.common.constant.framework;

/**
 * 安全相关常量
 */
public class SecurityConstant {

    /** Token前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** Token请求头 */
    public static final String AUTHORIZATION_HEADER = "Authorization";

    /** Token过期时间（小时） */
    public static final Integer TOKEN_EXPIRE_HOURS = 8;

    /** 密码最小长度 */
    public static final Integer PASSWORD_MIN_LENGTH = 6;

    private SecurityConstant() {
    }
}
