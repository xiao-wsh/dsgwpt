package com.md.basePlatform.exception;

/**
 * 业务异常 — 用于表示可预期的业务错误（如库存不足、用户不存在等）。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    /**
     * 构造业务异常。
     *
     * @param code    业务错误码
     * @param message 错误描述
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造业务异常（默认错误码 400）。
     *
     * @param message 错误描述
     */
    public BusinessException(String message) {
        this(400, message);
    }

    public int getCode() {
        return code;
    }
}
