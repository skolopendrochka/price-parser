package com.example.price_parser.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

@Configuration
public class ThreadPoolConfig {

    // Кастомный ExecutorService с фиксированным количеством потоков
    @Bean("customFixedThreadPool")
    public ExecutorService customFixedThreadPool() {
        // Используем 10 потоков для парсинга
        return Executors.newFixedThreadPool(10);
    }

    // ForkJoinPool для параллельной обработки
    @Bean("customForkJoinPool")
    public ForkJoinPool customForkJoinPool() {
        // Используем доступное количество процессоров
        return new ForkJoinPool(Runtime.getRuntime().availableProcessors());
    }
}