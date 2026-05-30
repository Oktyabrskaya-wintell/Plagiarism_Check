package com.plagiarism.exception;

public class ForbiddenException extends BaseException {
    public ForbiddenException(String message) {
        super(403, message);
    }

    public ForbiddenException() {
        this("禁止访问");
    }
}