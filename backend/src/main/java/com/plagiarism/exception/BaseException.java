package com.plagiarism.exception;

import lombok.Getter;

@Getter
public abstract class BaseException extends RuntimeException {
    private final Integer code;

    protected BaseException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    protected BaseException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}