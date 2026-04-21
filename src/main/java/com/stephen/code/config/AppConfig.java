package com.stephen.code.config;

public class AppConfig {
    private final String githubToken;
    private final String githubUsername;
    private final String githubOrganizationName;
    private final String namingPattern;

    public AppConfig(String githubToken, String githubUsername, String githubOrganizationName, String namingPattern) {
        this.githubToken = githubToken;
        this.githubUsername = githubUsername;
        this.githubOrganizationName = githubOrganizationName;
        this.namingPattern = namingPattern;
    }

    public String getGithubToken() {
        return githubToken;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public String getGithubOrganizationName() {
        return githubOrganizationName;
    }

    public String getNamingPattern() {
        return namingPattern;
    }

    public boolean hasOrganization() {
        return githubOrganizationName != null && !githubOrganizationName.isBlank();
    }
}