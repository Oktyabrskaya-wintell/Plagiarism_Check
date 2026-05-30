package com.plagiarism.common;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class ApiResult<T> {
    private Integer code;
    private String message;
    private T data;

    public ApiResult() {
    }

    public ApiResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<>(200, "操作成功", null);
    }

    /**
     * 成功响应，带数据
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(200, "操作成功", data);
    }

    /**
     * 成功响应，带数据和消息
     */
    public static <T> ApiResult<T> success(T data, String message) {
        return new ApiResult<>(200, message, data);
    }

    /**
     * 失败响应
     */
    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(500, message, null);
    }

    /**
     * 失败响应，带错误码
     */
    public static <T> ApiResult<T> error(Integer code, String message) {
        return new ApiResult<>(code, message, null);
    }

    /**
     * 未授权响应
     */
    public static <T> ApiResult<T> unauthorized() {
        return new ApiResult<>(401, "未授权", null);
    }

    /**
     * 禁止访问响应
     */
    public static <T> ApiResult<T> forbidden() {
        return new ApiResult<>(403, "禁止访问", null);
    }

    /**
     * 资源不存在响应
     */
    public static <T> ApiResult<T> notFound() {
        return new ApiResult<>(404, "资源不存在", null);
    }

    /**
     * 验证失败响应
     */
    public static <T> ApiResult<T> validationError(String message) {
        return new ApiResult<>(400, message, null);
    }
}