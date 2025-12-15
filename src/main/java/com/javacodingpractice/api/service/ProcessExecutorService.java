package com.javacodingpractice.api.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStreamWriter;

import org.springframework.stereotype.Service;

@Service
public class ProcessExecutorService {

    public Process startProcess(File directory, String... command) throws IOException {
        return new ProcessBuilder(command)
                .directory(directory)
                .start();
    }

    public void writeInput(Process process, String input) throws IOException {
        if (input != null && !input.isEmpty()) {
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))) {
                writer.write(input);
                writer.flush();
            }
        }
    }
}
