package ru.ryabchuk.concurrentfilereader.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class BenchmarkRequest {
    private int threadCount;
    private int fileSize;
}
