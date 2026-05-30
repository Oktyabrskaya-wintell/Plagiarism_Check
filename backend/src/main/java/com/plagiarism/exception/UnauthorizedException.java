package com.plagiarism.exception;

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(String message) {
        super(401, message);
    }

    public UnauthorizedException() {
        this("未授权访问");
    }
}