package com.stephen.code.infrastructure;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.annotations.SerializedName;
import com.stephen.code.exception.GitHubApiException;
import com.stephen.code.exception.RepositoryAlreadyExistsException;
import com.stephen.code.exception.UnauthorizedException;
import com.stephen.code.model.GitHubRepositoryResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

public class GitHubApiClientImpl implements GitHubApiClient {
    private static final Gson GSON = new Gson();

    private final HttpClient httpClient;

    public GitHubApiClientImpl() {
        this(HttpClient.newHttpClient());
    }

    GitHubApiClientImpl(HttpClient httpClient) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
    }

    @Override
    public GitHubRepositoryResponse createPublicRepository(URI endpoint, String token, String repositoryName) {
        Objects.requireNonNull(endpoint, "endpoint must not be null");
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("GitHub token khong duoc de trong.");
        }
        if (repositoryName == null || repositoryName.isBlank()) {
            throw new GitHubApiException(400, "Ten repository khong duoc de trong.");
        }

        String requestBody = GSON.toJson(new CreateRepositoryPayload(repositoryName, false));

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/vnd.github+json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return handleResponse(response, repositoryName);
        } catch (IOException ex) {
            throw new GitHubApiException(-1, "Khong the ket noi den GitHub API.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new GitHubApiException(-1, "Tien trinh goi GitHub API bi ngat.", ex);
        }
    }

    private GitHubRepositoryResponse handleResponse(HttpResponse<String> response, String repositoryName) {
        int statusCode = response.statusCode();
        String body = response.body();

        if (statusCode == 201) {
            CreateRepositorySuccessResponse parsed = safeFromJson(body, CreateRepositorySuccessResponse.class);
            if (parsed == null || parsed.name == null || parsed.name.isBlank()) {
                throw new GitHubApiException(statusCode, "GitHub tra ve 201 nhung du lieu repository khong hop le.");
            }
            return new GitHubRepositoryResponse(parsed.name, parsed.htmlUrl);
        }

        if (statusCode == 401) {
            throw new UnauthorizedException("GitHub token sai hoac thieu quyen tao repository.");
        }

        if (statusCode == 422) {
            throw new RepositoryAlreadyExistsException(
                    "Repository da ton tai hoac khong hop le: " + repositoryName);
        }

        throw new GitHubApiException(
                statusCode,
                "Tao repository that bai: " + extractErrorMessage(body));
    }

    private String extractErrorMessage(String body) {
        ErrorResponse parsed = safeFromJson(body, ErrorResponse.class);
        if (parsed != null && parsed.message != null && !parsed.message.isBlank()) {
            return parsed.message;
        }
        if (body == null || body.isBlank()) {
            return "Khong co chi tiet loi tu GitHub API.";
        }
        return body;
    }

    private <T> T safeFromJson(String body, Class<T> targetType) {
        if (body == null || body.isBlank()) {
            return null;
        }

        try {
            return GSON.fromJson(body, targetType);
        } catch (JsonSyntaxException ex) {
            return null;
        }
    }

    private static final class CreateRepositoryPayload {
        private final String name;

        @SerializedName("private")
        private final boolean privateRepository;

        private CreateRepositoryPayload(String name, boolean privateRepository) {
            this.name = name;
            this.privateRepository = privateRepository;
        }
    }

    private static final class CreateRepositorySuccessResponse {
        private String name;

        @SerializedName("html_url")
        private String htmlUrl;
    }

    private static final class ErrorResponse {
        private String message;
    }
}