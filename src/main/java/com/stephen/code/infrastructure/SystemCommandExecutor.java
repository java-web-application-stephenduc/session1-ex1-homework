package com.stephen.code.infrastructure;

import java.nio.file.Path;

public interface SystemCommandExecutor {
    CommandResult executeInCmd(Path workingDirectory, String cmdCommand, boolean inheritIO);
}
