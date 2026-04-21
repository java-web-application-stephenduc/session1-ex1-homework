package com.stephen.code.model;

public record CreatedRepository(
        String repositoryName,
        String owner,
        String htmlUrl,
        String authenticatedRemoteUrl) {
}