package ru.ryabchuk.concurrentfilereader.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkRequest;
import ru.ryabchuk.concurrentfilereader.dto.BenchmarkResponse;
import ru.ryabchuk.concurrentfilereader.service.FileService;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/benchmark")
@RequiredArgsConstructor
public class BenchmarkController {
    private final FileService fileService;

    @PostMapping
    public ResponseEntity<BenchmarkResponse> readFile(@RequestBody BenchmarkRequest request) throws IOException {
        return ResponseEntity.status(HttpStatus.OK).body(fileService.readFile(request));
    }
}

