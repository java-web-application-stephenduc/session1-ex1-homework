package com.stephen.code.service;

import com.stephen.code.config.AppConfig;
import com.stephen.code.exception.ValidationException;
import com.stephen.code.infrastructure.GitHubApiClient;
import com.stephen.code.model.CreatedRepository;
import com.stephen.code.model.GitHubRepositoryResponse;

import java.net.URI;
import java.util.IllegalFormatException;
import java.util.Objects;

public class GitHubServiceImpl implements GitHubService {
    private static final String PERSONAL_REPO_ENDPOINT = "https://api.github.com/user/repos";
    private static final String ORG_REPO_ENDPOINT_TEMPLATE = "https://api.github.com/orgs/%s/repos";

    private final AppConfig appConfig;
    private final GitHubApiClient gitHubApiClient;

    public GitHubServiceImpl(AppConfig appConfig, GitHubApiClient gitHubApiClient) {
        this.appConfig = Objects.requireNonNull(appConfig, "appConfig must not be null");
        this.gitHubApiClient = Objects.requireNonNull(gitHubApiClient, "gitHubApiClient must not be null");
    }

    @Override
    public CreatedRepository createHomeworkRepository(int sessionNumber, int exerciseNumber) {
        validateInput(sessionNumber, exerciseNumber);

        String repositoryName = buildRepositoryName(sessionNumber, exerciseNumber);
        URI endpoint = resolveCreateRepositoryEndpoint();

        GitHubRepositoryResponse apiResponse = gitHubApiClient.createPublicRepository(endpoint,
                appConfig.getGithubToken(), repositoryName);

        String owner = resolveOwner();
        String htmlUrl = buildHtmlUrl(repositoryName, owner, apiResponse);
        String authenticatedRemoteUrl = "https://"
                + appConfig.getGithubToken()
                + "@github.com/"
                + owner
                + "/"
                + repositoryName
                + ".git";

        return new CreatedRepository(repositoryName, owner, htmlUrl, authenticatedRemoteUrl);
    }

    private void validateInput(int sessionNumber, int exerciseNumber) {
        if (sessionNumber <= 0) {
            throw new ValidationException("Session phai lon hon 0.");
        }
        if (exerciseNumber <= 0) {
            throw new ValidationException("Ex phai lon hon 0.");
        }
    }

    private String buildRepositoryName(int sessionNumber, int exerciseNumber) {
        try {
            return String.format(appConfig.getNamingPattern(), sessionNumber, exerciseNumber);
        } catch (IllegalFormatException ex) {
            throw new ValidationException("naming.pattern khong hop le: " + appConfig.getNamingPattern(), ex);
        }
    }

    private URI resolveCreateRepositoryEndpoint() {
        if (appConfig.hasOrganization()) {
            return URI.create(String.format(ORG_REPO_ENDPOINT_TEMPLATE, appConfig.getGithubOrganizationName()));
        }
        return URI.create(PERSONAL_REPO_ENDPOINT);
    }

    private String resolveOwner() {
        return appConfig.hasOrganization()
                ? appConfig.getGithubOrganizationName()
                : appConfig.getGithubUsername();
    }

    private String buildHtmlUrl(String repositoryName, String owner, GitHubRepositoryResponse apiResponse) {
        if (apiResponse.htmlUrl() != null && !apiResponse.htmlUrl().isBlank()) {
            return apiResponse.htmlUrl();
        }
        return "https://github.com/" + owner + "/" + repositoryName;
    }
}
