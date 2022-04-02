package com.ruoyi.common.exception;

/**
 * @author democxy
 * @version 2022/4/2 23:43
 */
public class AppAuthException extends RuntimeException {

    protected final String message;

    public AppAuthException(String message) {
        this.message = message;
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
