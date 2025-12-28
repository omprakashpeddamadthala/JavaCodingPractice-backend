package com.javacodingpractice.api.service.impl;

import com.javacodingpractice.api.model.dto.CompileRequest;
import com.javacodingpractice.api.model.dto.CompileResponse;
import com.javacodingpractice.api.service.CompilerService;
import com.javacodingpractice.api.service.ProcessExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CompilerServiceImpl implements CompilerService {

    @Autowired
    private Environment environment;

    @Override
    public CompileResponse compileAndRun(CompileRequest request) {
        log.info("Received compilation request for language: {} with version: {}", request.getLanguage(),
                request.getVersion());

        if (!"java".equalsIgnoreCase(request.getLanguage())) {
            log.warn("Unsupported language: {}", request.getLanguage());
            throw new IllegalArgumentException("Only java is supported");
        }

        String className = request.getFilename() != null ? request.getFilename() : "Main";
        Path tempDir = null;

        try {
            tempDir = Files.createTempDirectory("java-practice-");
            log.debug("Created temp directory: {}", tempDir);

            Path sourceFile = tempDir.resolve(className + ".java");
            Files.writeString(sourceFile, request.getCode());

            long startTime = System.nanoTime();

            // Step 1: Compile
            String javacPath = getExecutablePath("javac", request.getVersion());
            log.info("Using compiler: {}", javacPath);

            // Build compile command based on Java version:
            // - Java 8: No --release flag (introduced in Java 9), no --enable-preview
            // - Java 9-16: Use --release flag, no --enable-preview
            // - Java 17+: Use --release flag with --enable-preview
            Process compileProcess;
            if (request.getVersion() <= 8) {
                // Java 8 doesn't support --release flag
                compileProcess = startProcess(tempDir.toFile(), javacPath, sourceFile.toString());
            } else if (request.getVersion() >= 17) {
                compileProcess = startProcess(tempDir.toFile(), javacPath, "--release",
                        String.valueOf(request.getVersion()), "--enable-preview", sourceFile.toString());
            } else {
                compileProcess = startProcess(tempDir.toFile(), javacPath, "--release",
                        String.valueOf(request.getVersion()), sourceFile.toString());
            }
            String compileErrors = readStream(compileProcess.getErrorStream());
            boolean compiled = compileProcess.waitFor(10, TimeUnit.SECONDS);

            if (!compiled || compileProcess.exitValue() != 0) {
                log.info("Compilation failed for file: {}", className);
                return buildResponse(compileErrors, "Compilation Error", 0, 0);
            }

            // Step 2: Run
            String javaPath = getExecutablePath("java", request.getVersion());
            log.info("Using runtime: {}", javaPath);

            // Only use --enable-preview for Java 17+ (must match compile flags)
            Process runProcess;
            if (request.getVersion() >= 17) {
                runProcess = startProcess(tempDir.toFile(), javaPath, "--enable-preview", "-cp", ".", className);
            } else {
                runProcess = startProcess(tempDir.toFile(), javaPath, "-cp", ".", className);
            }

            if (request.getStdin() != null && !request.getStdin().isEmpty()) {
                writeInput(runProcess, request.getStdin());
            }

            String output = readStream(runProcess.getInputStream());
            String errors = readStream(runProcess.getErrorStream());
            boolean finished = runProcess.waitFor(10, TimeUnit.SECONDS);

            long endTime = System.nanoTime();
            long timeTaken = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);

            if (!finished) {
                runProcess.destroy();
                log.warn("Execution timed out for file: {}", className);
                return buildResponse("Time Limit Exceeded", "Time Limit Exceeded", 0, 0);
            }

            String fullOutput = output + (errors.isEmpty() ? "" : "\nError:\n" + errors);
            log.info("Execution successful. Time: {}ms", timeTaken);

            return buildResponse(fullOutput, "Accepted", timeTaken, 0);

        } catch (Exception e) {
            log.error("Internal compiler error", e);
            return buildResponse("Internal Error: " + e.getMessage(), "Internal Error", 0, 0);
        } finally {
            if (tempDir != null) {
                deleteDirectory(tempDir.toFile());
                log.debug("Cleaned up temp directory: {}", tempDir);
            }
        }
    }

    private String getExecutablePath(String command, int version) {
        String envVar = "JAVA_" + version + "_HOME";
        String homeDir = environment.getProperty(envVar);

        if (homeDir != null && !homeDir.isEmpty()) {
            Path binPath = Path.of(homeDir, "bin",
                    command + (System.getProperty("os.name").toLowerCase().contains("win") ? ".exe" : ""));
            if (Files.exists(binPath)) {
                return binPath.toString();
            }
            log.warn("Environment variable {} found but binary {} does not exist. Falling back to default.", envVar,
                    binPath);
        } else {
            log.debug("Environment variable {} not set. Falling back to default {}.", envVar, command);
        }

        return command; // Fallback to system path
    }

    private Process startProcess(File directory, String... command) throws IOException {
        return new ProcessBuilder(command)
                .directory(directory)
                .start();
    }

    private void writeInput(Process process, String input) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
            writer.write(input);
            writer.flush();
        }
    }

    private CompileResponse buildResponse(String output, String statusDesc, long timeMs, long memory) {
        // Status ID mapping: 3 for Accepted, 1 for others (Compilation Error, etc.)
        int statusId = "Accepted".equals(statusDesc) ? 3 : 1;

        return CompileResponse.builder()
                .data(CompileResponse.ResponseData.builder()
                        .output(output)
                        .codeStatus(CompileResponse.CodeStatus.builder()
                                .id(statusId)
                                .description(statusDesc)
                                .build())
                        .time(String.format("%.3f", timeMs / 1000.0)) // Convert to seconds
                        .memory(memory)
                        .build())
                .build();
    }

    private String readStream(InputStream inputStream) {
        return new BufferedReader(new InputStreamReader(inputStream))
                .lines().collect(Collectors.joining("\n"));
    }

    private void deleteDirectory(File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File f : files) {
                    deleteDirectory(f);
                }
            }
        }
        file.delete();
    }
}
