package com.scm.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class R<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 响应码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 成功响应
     * @param data 响应数据
     * @param <T> 响应数据类型
     * @return 统一响应结果
     */
    public static <T> R<T> success(T data) {
        return new R<>(200, "成功", data);
    }

    /**
     * 成功响应
     * @param msg 响应消息
     * @param data 响应数据
     * @param <T> 响应数据类型
     * @return 统一响应结果
     */
    public static <T> R<T> success(String msg, T data) {
        return new R<>(200, msg, data);
    }

    /**
     * 成功响应
     * @param msg 响应消息
     * @param <T> 响应数据类型
     * @return 统一响应结果
     */
    public static <T> R<T> success(String msg) {
        return new R<>(200, msg, null);
    }

    /**
     * 失败响应
     * @param code 响应码
     * @param msg 响应消息
     * @param <T> 响应数据类型
     * @return 统一响应结果
     */
    public static <T> R<T> error(Integer code, String msg) {
        return new R<>(code, msg, null);
    }

    /**
     * 失败响应
     * @param msg 响应消息
     * @param <T> 响应数据类型
     * @return 统一响应结果
     */
    public static <T> R<T> error(String msg) {
        return new R<>(500, msg, null);
    }
}