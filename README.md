# Java CLI - Auto Create GitHub Repo And Push Homework

## 1. Project Overview

This project is a Java 21 CLI tool for Windows that automates:

- Creating GitHub repositories using GitHub REST API
- Resetting old local Git history in each homework folder
- Initializing Git and pushing code to a newly created repository

Repository naming pattern is configurable and defaults to:
`session%s-ex%s-homework`

## 2. Tech Stack

- Java 21
- Gradle
- ShadowJar plugin (`com.github.johnrengelman.shadow`) for fat JAR
- Launch4j plugin (`edu.sc.seis.launch4j`) for packaging to `.exe`
- `java.net.http.HttpClient` for GitHub API
- Gson `2.10.1` for JSON parsing
- dotenv-java `3.0.0` for loading `.env`

## 3. Architecture (3 Layers)

### Presentation Layer

- `App`
- `ConsoleUI`

Responsibilities:

- Show banner and logs
- Ask user input via `Scanner`
- Display final success/error messages

### Service Layer

- `GitHubService` / `GitHubServiceImpl`
- `GitCommandService` / `GitCommandServiceImpl`

Responsibilities:

- Build repository name from pattern
- Validate and normalize folder path
- Prepare and run Git command flow
- Handle business-level edge cases

### Infrastructure Layer

- `GitHubApiClient` / `GitHubApiClientImpl`
- `SystemCommandExecutor` / `SystemCommandExecutorImpl`

Responsibilities:

- Execute HTTP calls to GitHub API
- Execute OS commands through `ProcessBuilder` with `cmd /c`

## 4. Required Configuration

Create file `.env` in the same folder as the generated `GitHubTool.exe`.

Example:

```dotenv
GITHUB_TOKEN=ghp_xxx_token_here
GITHUB_USERNAME=your_username
# Leave empty to create personal repository
GITHUB_ORG_NAME=my-it-class-org
NAMING_PATTERN=session%s-ex%s-homework
```

Behavior:

- If `GITHUB_ORG_NAME` has value: create repo in Organization
- If empty: create repo in personal account

If `.env` is missing, the tool stops with an error.

## 5. Build And Run

Prerequisite (Windows CMD): point Java to JDK 21 before running Gradle.

```bat
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.10
set PATH=%JAVA_HOME%\bin;%PATH%
```

### Step 1: Build fat JAR and .exe

From project root:

```bat
gradlew.bat clean shadowJar launch4j
```

Output:

- Fat JAR in `build/libs`
- Auto-generated `run.bat` in `build/libs` (from custom Gradle task `createBatFile`)
- `GitHubTool.exe` in `build/launch4j` (default launch4j output)

### Step 2: Prepare configuration

Copy `.env.example` to `.env`, then fill your real values.

Place `.env` into the same folder as `GitHubTool.exe`.

### Step 3: Start CLI

Double-click `GitHubTool.exe` (or run from CMD in its folder).

## 6. Runtime Flow

1. Print welcome banner
2. Read `.env` from the same folder as `GitHubTool.exe`
3. Ask:
   - Session number
   - Total homework count
4. Loop for each homework:
   - Ask exercise number
   - Ask local folder path (drag-and-drop path supported)
   - Remove wrapping quotes from Windows drag-and-drop input
   - Run `rmdir /s /q .git` via CMD (if `.git` exists)
   - Create public repository via GitHub API
   - Run commands in order:
     - `git init`
     - `git add .`
     - `git commit -m "Submit homework"`
     - `git branch -M main`
     - `git remote add origin [tokenized-url]`
     - `git push -u origin main`
5. Print GitHub URL when push succeeds
6. Wait for Enter key (`Nhan Enter de thoat...`) before exiting

## 7. Edge Cases Handled

- `401 Unauthorized`: invalid token or insufficient scope
- `422 Unprocessable Entity`: repository already exists or invalid repo name
- Invalid directory: missing folder path or folder does not exist

## 8. Phase 3 - System Resilience And Logging

The `git push` command is executed with `ProcessBuilder.inheritIO()` inside `SystemCommandExecutorImpl`.

Why this matters:

- Git push progress is streamed directly to the same console
- User can see upload progress and authentication errors immediately
- No hidden buffering for push output, easier to monitor long-running pushes

For silent internal steps (`git init`, `git add`, `git commit`, `git branch`, `git remote`), output is captured and shown only when failures happen.
