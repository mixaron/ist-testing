package ru.ryabchuk.concurrentfilereader.service;

import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class FileGenerator {

    private Path cachedFile;
    private long cachedSize;

    public synchronized Path getOrCreate(long sizeMb) throws IOException {
        if (cachedFile != null && cachedSize == sizeMb) {
            return cachedFile;
        }

        cachedFile = generateFile(sizeMb);
        cachedSize = sizeMb;

        return cachedFile;
    }

    private Path generateFile(long sizeMb) throws IOException {
        Path path = Files.createTempFile("benchmark", ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            String line = "Benchmark test line 1234567890\n";
            long lines = (sizeMb * 1024 * 1024) / line.getBytes().length;

            for (long i = 0; i < lines; i++) {
                writer.write(line);
            }
        }

        return path;
    }
}
