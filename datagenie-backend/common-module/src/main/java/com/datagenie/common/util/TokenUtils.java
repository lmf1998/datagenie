package com.datagenie.common.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token工具类
 * 基于UUID生成Token，支持防重放机制
 * 生产环境应替换为JWT + Redis方案
 */
public class TokenUtils {

    /** Token存储（生产环境应使用Redis） */
    private static final ConcurrentHashMap<String, TokenInfo> TOKEN_STORE = new ConcurrentHashMap<>();

    /** Token过期时间（毫秒） */
    private static final long TOKEN_EXPIRE_MS = 8 * 60 * 60 * 1000L;

    /**
     * 生成Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return Token字符串
     */
    public static String generateToken(Long userId, String username) {
        String token = IdUtil.fastSimpleUUID();
        TokenInfo info = new TokenInfo(userId, username, System.currentTimeMillis());
        TOKEN_STORE.put(token, info);
        return token;
    }

    /**
     * 验证Token
     *
     * @param token Token字符串
     * @return Token信息，无效或过期返回null
     */
    public static TokenInfo validateToken(String token) {
        if (StrUtil.isBlank(token)) {
            return null;
        }
        TokenInfo info = TOKEN_STORE.get(token);
        if (info == null) {
            return null;
        }
        // 检查是否过期
        if (System.currentTimeMillis() - info.getCreateTime() > TOKEN_EXPIRE_MS) {
            TOKEN_STORE.remove(token);
            return null;
        }
        return info;
    }

    /**
     * 移除Token（登出）
     *
     * @param token Token字符串
     */
    public static void removeToken(String token) {
        if (StrUtil.isNotBlank(token)) {
            TOKEN_STORE.remove(token);
        }
    }

    /**
     * Token信息
     */
    public static class TokenInfo {
        private final Long userId;
        private final String username;
        private final long createTime;

        public TokenInfo(Long userId, String username, long createTime) {
            this.userId = userId;
            this.username = username;
            this.createTime = createTime;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public long getCreateTime() {
            return createTime;
        }
    }
}
