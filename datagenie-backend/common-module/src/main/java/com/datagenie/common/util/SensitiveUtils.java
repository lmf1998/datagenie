package com.datagenie.common.util;

import com.datagenie.common.enums.SensitiveType;

/**
 * 脱敏工具类
 */
public class SensitiveUtils {

    /**
     * 执行脱敏操作
     *
     * @param value 原始值
     * @param type  脱敏类型
     * @return 脱敏后的值
     */
    public static String desensitize(String value, SensitiveType type) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        switch (type) {
            case PHONE:
                // 13812345678 -> 138****5678
                return value.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            case ID_CARD:
                // 110101199001011234 -> 110101********1234
                return value.replaceAll("(\\d{6})\\d{8}(\\w{4})", "$1********$2");
            case BANK:
                // 6222021234567890123 -> 6222 **** **** 0123
                return value.replaceAll("(\\d{4})\\d{8}(\\d{4})", "$1 **** **** $2");
            case NAME:
                // 保留第一个字，后面全部替换为*
                if (value.length() <= 1) {
                    return value;
                }
                String firstName = value.substring(0, 1);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < value.length() - 1; i++) {
                    sb.append("*");
                }
                return firstName + sb.toString();
            case EMAIL:
                // test@example.com -> t***t@example.com
                return value.replaceAll("(^.)[^@]*(@.*$)", "$1***$2");
            case ADDRESS:
                // 保留前6个字符，后面用*替代
                if (value.length() <= 6) {
                    return value;
                }
                return value.substring(0, 6) + "****";
            default:
                return value;
        }
    }
}
