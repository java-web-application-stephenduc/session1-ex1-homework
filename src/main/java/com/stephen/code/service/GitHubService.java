package com.stephen.code.service;

import com.stephen.code.model.CreatedRepository;

public interface GitHubService {
    CreatedRepository createHomeworkRepository(int sessionNumber, int exerciseNumber);
}
