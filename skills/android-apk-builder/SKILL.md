
---
name: android-apk-builder
description: Build, configure, debug, and verify Android APKs using Gradle and GitHub Actions. Use when a repository needs an Android APK build workflow or an existing build is failing.
---

# Android APK Builder

## Purpose
Build Android applications from an existing source repository and produce a verifiable APK artifact.

## Instructions

### 1. Inspect the project
- Inspect the repository structure before making changes.
- Identify the Android application module, usually `app/`.
- Locate `settings.gradle` or `settings.gradle.kts`.
- Locate the root and module Gradle build files.
- Check the Gradle wrapper and Android SDK configuration.
- Never assume the project structure without verifying it.

### 2. Configure the build
- Use the Gradle wrapper (`./gradlew`) whenever available.
- Verify that the Android application plugin is configured.
- Verify that the application module is included in the Gradle settings.
- Use a compatible JDK and Android Gradle Plugin version.
- Avoid replacing existing project configuration unnecessarily.

### 3. Build the APK
Run the appropriate command after inspecting the project:

```bash
./gradlew :app:assembleDebug
```

If the module has a different name, use its actual Gradle path.

### 4. Configure GitHub Actions
- Use a workflow triggered by pushes and pull requests.
- Check out the repository.
- Configure the required JDK.
- Configure Android SDK only when needed.
- Run the verified Gradle build command.
- Upload the generated APK using an artifact upload action.
- Do not report success if the build fails.

### 5. Diagnose failures
When a build fails:
- Read the complete error message.
- Identify the failing task and its cause.
- Inspect the relevant Gradle files and workflow.
- Make the smallest justified correction.
- Never hide errors or claim that a failed build succeeded.

### 6. Verify the result
Confirm that:
- The Gradle build completed successfully.
- The APK exists in the expected output directory.
- The APK artifact was uploaded successfully.
- The user can access the generated APK.

Typical output:

`app/build/outputs/apk/debug/app-debug.apk`

### 7. Safety rules
- Do not delete project files without justification.
- Preserve existing application functionality.
- Do not overwrite user changes unnecessarily.
- Never expose secrets, tokens, or credentials.
- Ask for authorization before destructive changes.

## Completion report
Provide:
1. Changes made.
2. Build status.
3. Exact APK artifact location.
4. Any remaining errors or limitations.

Never claim an APK is ready unless its successful build and availability have been verified.

