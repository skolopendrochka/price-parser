package com.example.price_parser.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ParserMetrics {
    private final Counter successCounter;
    private final Counter errorCounter;
    private final Counter totalUrlsCounter;
    private final Timer parsingTimer;

    public ParserMetrics(MeterRegistry registry) {
        this.successCounter = Counter.builder("parser.success.count")
                .description("Количество успешных парсингов")
                .register(registry);

        this.errorCounter = Counter.builder("parser.error.count")
                .description("Количество ошибок парсинга")
                .register(registry);

        this.totalUrlsCounter = Counter.builder("parser.urls.total")
                .description("Общее количество URL для парсинга")
                .register(registry);

        this.parsingTimer = Timer.builder("parser.execution.time")
                .description("Время выполнения парсинга")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry);
    }

    public void incrementSuccess() {
        successCounter.increment();
    }

    public void incrementError() {
        errorCounter.increment();
    }

    public void incrementTotalUrls(int count) {
        totalUrlsCounter.increment(count);
    }

    public Timer.Sample startTimer() {
        return Timer.start();
    }

    public void stopTimer(Timer.Sample sample) {
        sample.stop(parsingTimer);
    }

    public void recordTime(long duration, TimeUnit unit) {
        parsingTimer.record(duration, unit);
    }
}