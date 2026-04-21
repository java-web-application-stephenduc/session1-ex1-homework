package com.stephen.code.infrastructure;

import com.stephen.code.model.GitHubRepositoryResponse;

import java.net.URI;

public interface GitHubApiClient {
    GitHubRepositoryResponse createPublicRepository(URI endpoint, String token, String repositoryName);
}