package com.stephen.code.infrastructure;

public record CommandResult(int exitCode, String standardOutput, String standardError) {
    public boolean isSuccess() {
        return exitCode == 0;
    }
}
