package com.stephen.code.exception;

public class UnauthorizedException extends GitHubApiException {
    public UnauthorizedException(String message) {
        super(401, message);
    }
}