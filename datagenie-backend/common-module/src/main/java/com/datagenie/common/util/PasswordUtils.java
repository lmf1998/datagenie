package com.datagenie.common.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码工具类
 */
public class PasswordUtils {

    /**
     * 加密密码（使用BCrypt）
     *
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public static String encrypt(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /**
     * 校验密码
     *
     * @param rawPassword     明文密码
     * @param encryptedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean check(String rawPassword, String encryptedPassword) {
        return BCrypt.checkpw(rawPassword, encryptedPassword);
    }

    /**
     * 校验密码（别名方法）
     *
     * @param rawPassword     明文密码
     * @param encryptedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean verify(String rawPassword, String encryptedPassword) {
        return check(rawPassword, encryptedPassword);
    }
}
