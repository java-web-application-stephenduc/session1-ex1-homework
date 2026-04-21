package com.stephen.code.service;

import java.nio.file.Path;

public interface GitCommandService {
    Path validateAndNormalizeDirectory(String rawPath);

    void removeExistingGitDirectory(Path exerciseDirectory);

    void pushHomework(Path exerciseDirectory, String authenticatedRemoteUrl);
}
