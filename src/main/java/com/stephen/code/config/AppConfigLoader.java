package com.stephen.code.config;

import com.stephen.code.exception.ConfigurationException;
import io.github.cdimascio.dotenv.Dotenv;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppConfigLoader {
    private static final String DOT_ENV_FILE_NAME = ".env";

    private static final String TOKEN_KEY = "GITHUB_TOKEN";
    private static final String USERNAME_KEY = "GITHUB_USERNAME";
    private static final String ORG_NAME_KEY = "GITHUB_ORG_NAME";
    private static final String NAMING_PATTERN_KEY = "NAMING_PATTERN";

    private static final String DEFAULT_NAMING_PATTERN = "session%s-ex%s-homework";

    public AppConfig load() {
        Path configFilePath = resolveConfigFilePath();
        Dotenv dotenv = Dotenv.configure()
                .directory(configFilePath.getParent().toString())
                .filename(DOT_ENV_FILE_NAME)
                .load();

        String token = readRequiredValue(dotenv.get(TOKEN_KEY), TOKEN_KEY);
        String username = readRequiredValue(dotenv.get(USERNAME_KEY), USERNAME_KEY);
        String organizationName = readOptionalValue(dotenv.get(ORG_NAME_KEY));

        String namingPattern = readOptionalValue(dotenv.get(NAMING_PATTERN_KEY));
        if (namingPattern.isBlank()) {
            namingPattern = DEFAULT_NAMING_PATTERN;
        }

        return new AppConfig(token, username, organizationName, namingPattern);
    }

    private Path resolveConfigFilePath() {
        Path executionDirectory = resolveExecutionDirectory();
        Path dotEnvBesideExecutable = executionDirectory.resolve(DOT_ENV_FILE_NAME);
        if (Files.exists(dotEnvBesideExecutable)) {
            return dotEnvBesideExecutable;
        }

        throw new ConfigurationException(
                "Khong tim thay file .env cung thu muc voi GitHubTool.exe.");
    }

    private Path resolveExecutionDirectory() {
        try {
            Path codeSourcePath = Paths
                    .get(AppConfigLoader.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                    .toAbsolutePath();
            if (Files.isDirectory(codeSourcePath)) {
                return codeSourcePath;
            }

            Path parent = codeSourcePath.getParent();
            if (parent != null) {
                return parent;
            }
        } catch (URISyntaxException | SecurityException ex) {
            return Paths.get("").toAbsolutePath();
        }

        return Paths.get("").toAbsolutePath();
    }

    private String readRequiredValue(String value, String keyName) {
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Thieu cau hinh bat buoc: " + keyName);
        }
        return value.trim();
    }

    private String readOptionalValue(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}