package com.stephen.code.service;

import com.stephen.code.exception.CommandExecutionException;
import com.stephen.code.exception.ValidationException;
import com.stephen.code.infrastructure.CommandResult;
import com.stephen.code.infrastructure.SystemCommandExecutor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

public class GitCommandServiceImpl implements GitCommandService {
    private final SystemCommandExecutor systemCommandExecutor;

    public GitCommandServiceImpl(SystemCommandExecutor systemCommandExecutor) {
        this.systemCommandExecutor = Objects.requireNonNull(systemCommandExecutor,
                "systemCommandExecutor must not be null");
    }

    @Override
    public Path validateAndNormalizeDirectory(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            throw new ValidationException("Ban chua nhap duong dan.");
        }

        String sanitizedPath = removeWrappingQuotes(rawPath.trim());
        if (sanitizedPath.isBlank()) {
            throw new ValidationException("Duong dan sau khi xu ly dang rong.");
        }

        Path exerciseDirectory = Paths.get(sanitizedPath).toAbsolutePath().normalize();
        if (!Files.exists(exerciseDirectory) || !Files.isDirectory(exerciseDirectory)) {
            throw new ValidationException("Thu muc khong ton tai: " + exerciseDirectory);
        }

        return exerciseDirectory;
    }

    @Override
    public void removeExistingGitDirectory(Path exerciseDirectory) {
        runCommand(
                exerciseDirectory,
                "if exist .git rmdir /s /q .git",
                false,
                "Khong the xoa thu muc .git cu.");
    }

    @Override
    public void pushHomework(Path exerciseDirectory, String authenticatedRemoteUrl) {
        if (authenticatedRemoteUrl == null || authenticatedRemoteUrl.isBlank()) {
            throw new ValidationException("Remote URL khong duoc de trong.");
        }

        runCommand(exerciseDirectory, "git init", false, "Khong the chay git init.");
        runCommand(exerciseDirectory, "git add .", false, "Khong the chay git add .");
        runCommand(exerciseDirectory, "git commit -m \"Submit homework\"", false, "Khong the chay git commit.");
        runCommand(exerciseDirectory, "git branch -M main", false, "Khong the chay git branch -M main.");
        runCommand(
                exerciseDirectory,
                "git remote add origin \"" + authenticatedRemoteUrl + "\"",
                false,
                "Khong the chay git remote add origin.");

        // inheritIO giup hien thi tien trinh git push truc tiep tren console.
        runCommand(exerciseDirectory, "git push -u origin main", true, "Khong the chay git push.");
    }

    private void runCommand(Path workingDirectory, String cmdCommand, boolean inheritIO, String errorMessage) {
        CommandResult result = systemCommandExecutor.executeInCmd(workingDirectory, cmdCommand, inheritIO);

        if (!result.isSuccess()) {
            String safeCommand = maskToken(cmdCommand);
            String output = compactOutput(result.standardOutput());

            String finalMessage = errorMessage
                    + " ExitCode="
                    + result.exitCode()
                    + ". Command="
                    + safeCommand
                    + (output.isEmpty() ? "" : ". Output=" + output);

            throw new CommandExecutionException(safeCommand, result.exitCode(), finalMessage);
        }
    }

    private String removeWrappingQuotes(String path) {
        String normalized = path;
        if (normalized.startsWith("\"") && normalized.endsWith("\"") && normalized.length() >= 2) {
            normalized = normalized.substring(1, normalized.length() - 1).trim();
        }
        return normalized;
    }

    private String compactOutput(String output) {
        if (output == null || output.isBlank()) {
            return "";
        }

        String singleLine = output.replace(System.lineSeparator(), " | ").trim();
        int maxLength = 600;
        if (singleLine.length() > maxLength) {
            return singleLine.substring(0, maxLength) + "...";
        }
        return singleLine;
    }

    private String maskToken(String command) {
        return command.replaceAll("https://[^@\\s\"]+@github\\.com", "https://***@github.com");
    }
}