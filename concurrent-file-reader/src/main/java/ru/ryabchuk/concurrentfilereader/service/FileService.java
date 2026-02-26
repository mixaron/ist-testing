package ru.ryabchuk.concurrentfilereader.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkRequest;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkResponse;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class FileService {
    private final FileGenerator fileGenerator;

    public BenchmarkResponse readFile(BenchmarkRequest request) throws IOException {
        int threadCount = request.getThreadCount();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        Path filePath = fileGenerator.getOrCreate(request.getFileSize());

        long fileSize = Files.size(filePath);
        long chunkSize = fileSize / threadCount;

        List<CompletableFuture<Long>> futures = new ArrayList<>();

        try {
            long startTimer = System.currentTimeMillis();

            for (int i = 0; i < threadCount; i++) {
                long start = i * chunkSize;
                long end = (i == threadCount - 1) ? fileSize : (i + 1) * chunkSize;

                CompletableFuture<Long> future = CompletableFuture.supplyAsync(
                        () -> readChunk(filePath, start, end), executor);

                futures.add(future);
            }

            CompletableFuture<Void> all = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0])
            );
            all.join();

            long totalBytes = futures.stream()
                    .mapToLong(CompletableFuture::join)
                    .sum();

            long endTimer = System.currentTimeMillis();

            return new BenchmarkResponse(request.getThreadCount(),
                    (endTimer - startTimer) / 1000.0, totalBytes / 1024 / 1024);
        } finally {
            executor.shutdown();
        }
    }

    private long readChunk(Path path, long start, long end) {
        try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "r")) {

            raf.seek(start);

            byte[] buffer = new byte[8192];
            long bytesToRead = end - start;
            long totalRead = 0;

            while (bytesToRead > 0) {
                int read = raf.read(buffer, 0,
                        (int) Math.min(buffer.length, bytesToRead));

                if (read == -1) break;

                bytesToRead -= read;
                totalRead += read;
            }

            return totalRead;

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}