package com.ruoyi.common.exception;

/**
 * @author democxy
 * @version 2022/4/2 23:43
 */
public class AppAuthException extends RuntimeException {

    protected final int code;
    protected final String message;

    public AppAuthException(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    /**
     * Returns the detail message string of this throwable.
     *
     * @return the detail message string of this {@code Throwable} instance
     * (which may be {@code null}).
     */
    @Override
    public String getMessage() {
        return this.message;
    }
}
