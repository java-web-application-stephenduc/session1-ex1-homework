package com.stephen.code.infrastructure;

import com.stephen.code.exception.CommandExecutionException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;

public class SystemCommandExecutorImpl implements SystemCommandExecutor {
    @Override
    public CommandResult executeInCmd(Path workingDirectory, String cmdCommand, boolean inheritIO) {
        Objects.requireNonNull(workingDirectory, "workingDirectory must not be null");
        Objects.requireNonNull(cmdCommand, "cmdCommand must not be null");

        ProcessBuilder processBuilder = new ProcessBuilder("cmd", "/c", cmdCommand);
        processBuilder.directory(workingDirectory.toFile());

        if (inheritIO) {
            processBuilder.inheritIO();
        } else {
            processBuilder.redirectErrorStream(true);
        }

        try {
            Process process = processBuilder.start();
            String output = "";

            if (!inheritIO) {
                output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            }

            int exitCode = process.waitFor();
            return new CommandResult(exitCode, output, "");
        } catch (IOException ex) {
            throw new CommandExecutionException(
                    maskToken(cmdCommand),
                    -1,
                    "Khong the chay lenh CMD: " + ex.getMessage(),
                    ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new CommandExecutionException(
                    maskToken(cmdCommand),
                    -1,
                    "Tien trinh command bi ngat.",
                    ex);
        }
    }

    private String maskToken(String command) {
        return command.replaceAll("https://[^@\\s\"]+@github\\.com", "https://***@github.com");
    }
}
