package ru.ryabchuk.concurrentfilereader.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class BenchmarkResponse {
    private int threadCount;
    private double leadTime;
    private long totalBytes;
}
