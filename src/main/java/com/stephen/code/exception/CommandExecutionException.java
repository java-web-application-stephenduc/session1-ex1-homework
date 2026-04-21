package com.stephen.code.exception;

public class CommandExecutionException extends RuntimeException {
    private final String command;
    private final int exitCode;

    public CommandExecutionException(String command, int exitCode, String message) {
        super(message);
        this.command = command;
        this.exitCode = exitCode;
    }

    public CommandExecutionException(String command, int exitCode, String message, Throwable cause) {
        super(message, cause);
        this.command = command;
        this.exitCode = exitCode;
    }

    public String getCommand() {
        return command;
    }

    public int getExitCode() {
        return exitCode;
    }
}