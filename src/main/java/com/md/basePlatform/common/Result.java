package com.md.basePlatform.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 统一 API 响应格式。
 * <p>
 * 所有 REST 接口均通过此类包装返回，确保前端收到一致的响应结构：
 * <pre>{@code
 *   { "code": 200, "message": "success", "data": {...} }
 * }</pre>
 *
 * @param <T> 响应数据类型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ==================== 成功响应 ====================

    /** 成功（带数据） */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功（无数据） */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /** 创建成功（201） */
    public static <T> Result<T> created(T data) {
        return new Result<>(201, "创建成功", data);
    }

    // ==================== 失败响应 ====================

    /** 自定义错误 */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    /** 400 Bad Request */
    public static <T> Result<T> badRequest(String message) {
        return new Result<>(400, message, null);
    }

    /** 401 Unauthorized */
    public static <T> Result<T> unauthorized(String message) {
        return new Result<>(401, message, null);
    }

    /** 403 Forbidden */
    public static <T> Result<T> forbidden(String message) {
        return new Result<>(403, message, null);
    }

    /** 404 Not Found */
    public static <T> Result<T> notFound(String message) {
        return new Result<>(404, message, null);
    }

    /** 409 Conflict */
    public static <T> Result<T> conflict(String message) {
        return new Result<>(409, message, null);
    }

    /** 500 Internal Server Error */
    public static <T> Result<T> serverError(String message) {
        return new Result<>(500, message, null);
    }

    // ==================== 分页快捷 ====================

    /**
     * 创建分页成功响应。
     * <p>内部构造 {@link PageResult}，统一放入 {@code data} 字段。
     */
    public static <T> Result<PageResult<T>> page(PageResult<T> pageResult) {
        return new Result<>(200, "success", pageResult);
    }

    // ==================== Getters ====================

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
