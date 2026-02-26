package ru.ryabchuk.concurrentfilereader.integration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkRequest;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkResponse;
import ru.ryabchuk.concurrentfilereader.service.FileService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class FileServiceTest {

    @Autowired
    private FileService fileService;

    @ParameterizedTest(name = "Benchmark with {0} threads")
    @ValueSource(ints = {1, 4, 8, 10})
    void benchmarkWithDifferentThreads(int threadCount) throws IOException {
        List<Double> results = new ArrayList<>();
        BenchmarkRequest request = new BenchmarkRequest(threadCount, 2000);

        int warmup = 3;
        for (int i = 0; i < warmup; i++) {
            fileService.readFile(request);
        }

        int runs = 10;
        for (int i = 0; i < runs; i++) {
            BenchmarkResponse response = fileService.readFile(request);
            results.add(response.getLeadTime());
        }

        double avg = results.stream().mapToDouble(Double::doubleValue).average().orElse(-1.0);
        double min = results.stream().mapToDouble(Double::doubleValue).min().orElse(-1.0);
        double max = results.stream().mapToDouble(Double::doubleValue).max().orElse(-1.0);

        System.out.printf(
                "Threads: %d | avg: %.2f s | min: %.2f s | max: %.2f s%n", threadCount, avg, min, max
        );

        /*
        * Threads: 1 | avg: 0,82 s | min: 0,79 s | max: 0,90 s
        * Threads: 4 | avg: 0,39 s | min: 0,37 s | max: 0,41 s
        * Threads: 8 | avg: 0,34 s | min: 0,31 s | max: 0,44 s
        * Threads: 10 | avg: 0,34 s | min: 0,28 s | max: 0,45 s
         * */
    }
}