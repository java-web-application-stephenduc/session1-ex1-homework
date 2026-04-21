package com.stephen.code.exception;

public class RepositoryAlreadyExistsException extends GitHubApiException {
    public RepositoryAlreadyExistsException(String message) {
        super(422, message);
    }
}