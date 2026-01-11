package com.example.price_parser.benchmark;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class ParserBenchmark {

    @Param({"1", "10", "100"})
    private int urlCount;

    private List<String> urls;

    @Setup
    public void setup() {
        urls = new ArrayList<>();
        for (int i = 0; i < urlCount; i++) {
            urls.add("https://example.com/product" + i);
        }
    }

    @Benchmark
    public void singleThreadParsing(Blackhole bh) {
        // Имитация однопоточного парсинга
        List<String> results = new ArrayList<>();
        for (String url : urls) {
            results.add(imitateParsing(url));
        }
        bh.consume(results);
    }

    @Benchmark
    public void parallelStreamParsing(Blackhole bh) {
        // Имитация параллельного парсинга
        List<String> results = urls.parallelStream()
                .map(this::imitateParsing)
                .collect(Collectors.toList());
        bh.consume(results);
    }

    private String imitateParsing(String url) {
        // Имитация работы парсера (задержка 10-30мс)
        try {
            Thread.sleep(10 + (long)(Math.random() * 20));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "Parsed: " + url;
    }
}
