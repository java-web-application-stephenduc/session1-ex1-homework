package com.stephen.code.presentation;

import com.stephen.code.config.AppConfig;
import com.stephen.code.config.AppConfigLoader;
import com.stephen.code.exception.CommandExecutionException;
import com.stephen.code.exception.ConfigurationException;
import com.stephen.code.exception.GitHubApiException;
import com.stephen.code.exception.RepositoryAlreadyExistsException;
import com.stephen.code.exception.UnauthorizedException;
import com.stephen.code.exception.ValidationException;
import com.stephen.code.infrastructure.GitHubApiClientImpl;
import com.stephen.code.infrastructure.SystemCommandExecutorImpl;
import com.stephen.code.model.CreatedRepository;
import com.stephen.code.service.GitCommandService;
import com.stephen.code.service.GitCommandServiceImpl;
import com.stephen.code.service.GitHubService;
import com.stephen.code.service.GitHubServiceImpl;

import java.nio.file.Path;
import java.util.Objects;

public class App {
    private final ConsoleUI consoleUI;
    private final AppConfigLoader appConfigLoader;

    public App() {
        this(new ConsoleUI(), new AppConfigLoader());
    }

    App(ConsoleUI consoleUI, AppConfigLoader appConfigLoader) {
        this.consoleUI = Objects.requireNonNull(consoleUI, "consoleUI must not be null");
        this.appConfigLoader = Objects.requireNonNull(appConfigLoader, "appConfigLoader must not be null");
    }

    public void run() {
        consoleUI.printBanner();

        try {
            AppConfig appConfig = appConfigLoader.load();
            GitHubService gitHubService = new GitHubServiceImpl(appConfig, new GitHubApiClientImpl());
            GitCommandService gitCommandService = new GitCommandServiceImpl(new SystemCommandExecutorImpl());
            executeFlow(gitHubService, gitCommandService);
        } catch (ConfigurationException ex) {
            consoleUI.printError("Khong the doc file cau hinh (.env): " + ex.getMessage());
        } catch (Exception ex) {
            consoleUI.printError("Loi khong mong muon: " + ex.getMessage());
        } finally {
            consoleUI.pauseForExit();
        }
    }

    private void executeFlow(GitHubService gitHubService, GitCommandService gitCommandService) {
        int sessionNumber = consoleUI.readPositiveInteger("Nhap so thu tu Session (VD: 1, 2): ");
        int totalExercises = consoleUI.readPositiveInteger("Nhap tong so bai tap can nop: ");

        for (int index = 0; index < totalExercises; index++) {
            consoleUI.printInfo("");
            consoleUI.printInfo("----- Bai tap " + (index + 1) + " / " + totalExercises + " -----");

            int exerciseNumber = consoleUI.readPositiveInteger("Nhap so thu tu bai tap (Ex): ");
            String rawExercisePath = consoleUI
                    .readLine("Keo tha thu muc chua code cua bai nay vao day va nhan Enter: ");

            try {
                Path exerciseDirectory = gitCommandService.validateAndNormalizeDirectory(rawExercisePath);
                consoleUI.printInfo("Dang xoa .git cu...");
                gitCommandService.removeExistingGitDirectory(exerciseDirectory);

                consoleUI.printInfo("Dang tao repo...");
                CreatedRepository createdRepository = gitHubService.createHomeworkRepository(sessionNumber,
                        exerciseNumber);

                consoleUI.printInfo("Dang push len GitHub...");
                gitCommandService.pushHomework(exerciseDirectory, createdRepository.authenticatedRemoteUrl());
                consoleUI.printSuccess("Push thanh cong: " + createdRepository.htmlUrl());
            } catch (ValidationException ex) {
                consoleUI.printError("Duong dan khong hop le: " + ex.getMessage());
            } catch (RepositoryAlreadyExistsException ex) {
                consoleUI.printError("Repo da ton tai (422): " + ex.getMessage());
            } catch (UnauthorizedException ex) {
                consoleUI.printError("Token khong hop le hoac het quyen (401): " + ex.getMessage());
                break;
            } catch (GitHubApiException ex) {
                consoleUI.printError("Loi GitHub API (" + ex.getStatusCode() + "): " + ex.getMessage());
            } catch (CommandExecutionException ex) {
                consoleUI.printError("Loi khi chay lenh CMD: " + ex.getMessage());
            }
        }
    }
}