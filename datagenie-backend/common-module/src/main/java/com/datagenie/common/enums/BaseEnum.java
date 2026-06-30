package com.datagenie.common.enums;

/**
 * 基础枚举接口
 */
public interface BaseEnum {

    /**
     * 获取枚举编码
     */
    Integer getCode();

    /**
     * 获取枚举描述
     */
    String getDescription();

    /**
     * 根据编码获取枚举
     *
     * @param enumClass 枚举类
     * @param code      编码
     * @param <T>       枚举类型
     * @return 枚举实例，未找到返回null
     */
    static <T extends BaseEnum> T getByCode(Class<T> enumClass, Integer code) {
        for (T t : enumClass.getEnumConstants()) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }
}
