package com.leumitdb.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class GeneratedDtoBoundaryTest {

    private static final Path BACKEND_ROOT = resolveBackendRoot();
    private static final Path MAIN_GENERATED_ROOT =
            BACKEND_ROOT.resolve("src/main/generated/java/com/applicationshell/generated/leumitdb");
    private static final Path TEST_GENERATED_ROOT =
            BACKEND_ROOT.resolve("src/test/generated/java/com/applicationshell/generated/leumitdb");
    private static final Path HANDWRITTEN_MAIN_ROOT = BACKEND_ROOT.resolve("src/main/java");
    private static final Path HANDWRITTEN_TEST_ROOT = BACKEND_ROOT.resolve("src/test/java");
    private static final Path API_README = BACKEND_ROOT.resolve("src/main/java/com/leumitdb/api/README.md");

    @Test
    void generatedLeumitDbRootsHaveExplicitPlaceholdersUntilCodegenWritesDtos() throws IOException {
        assertPlaceholderOnlyRoot(MAIN_GENERATED_ROOT);
        assertPlaceholderOnlyRoot(TEST_GENERATED_ROOT);
    }

    @Test
    void handwrittenSourcesDoNotDeclareGeneratedPackages() throws IOException {
        assertNoGeneratedPackageDeclarations(HANDWRITTEN_MAIN_ROOT);
        assertNoGeneratedPackageDeclarations(HANDWRITTEN_TEST_ROOT);
    }

    @Test
    void apiReadmeDocumentsGeneratedAndManualDtoBoundary() throws IOException {
        String readme = Files.readString(API_README);

        assertThat(readme).contains("com.applicationshell.generated.leumitdb");
        assertThat(readme).contains("backend/src/main/generated/java");
        assertThat(readme).contains("com.leumitdb");
        assertThat(readme).contains("Do not handwrite generated DTOs");
    }

    private static void assertPlaceholderOnlyRoot(Path root) throws IOException {
        assertThat(root).isDirectory();
        assertThat(root.resolve("README.md")).isRegularFile();

        try (Stream<Path> javaFiles = Files.walk(root).filter(path -> path.toString().endsWith(".java"))) {
            assertThat(javaFiles).as("Generated Java DTO files are deferred until codegen exists").isEmpty();
        }
    }

    private static void assertNoGeneratedPackageDeclarations(Path sourceRoot) throws IOException {
        try (Stream<Path> javaFiles = Files.walk(sourceRoot).filter(path -> path.toString().endsWith(".java"))) {
            assertThat(javaFiles)
                    .allSatisfy(path -> assertThat(packageDeclaration(path))
                            .doesNotStartWith("package com.applicationshell.generated"));
        }
    }

    private static String packageDeclaration(Path path) throws IOException {
        return Files.readAllLines(path).stream()
                .map(String::trim)
                .filter(line -> line.startsWith("package "))
                .findFirst()
                .orElse("");
    }

    private static Path resolveBackendRoot() {
        Path workingDirectory = Path.of(System.getProperty("user.dir"));
        if (workingDirectory.getFileName().toString().equals("backend")) {
            return workingDirectory;
        }
        return workingDirectory.resolve("backend");
    }
}
