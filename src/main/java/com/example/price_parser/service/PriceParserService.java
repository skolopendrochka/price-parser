package com.example.price_parser.service;

import com.example.price_parser.metrics.ParserMetrics;
import com.example.price_parser.model.Product;
import com.example.price_parser.parser.PriceParser;
import com.example.price_parser.repository.ProductRepository;
import io.micrometer.core.instrument.Timer;  // ВАЖНЫЙ ИМПОРТ
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class PriceParserService {

    private static final Logger log = LoggerFactory.getLogger(PriceParserService.class);

    private final ProductRepository productRepository;
    private final ExecutorService customFixedThreadPool;
    private final ForkJoinPool customForkJoinPool;
    private final ParserMetrics metrics;

    public PriceParserService(ProductRepository productRepository,
                              ExecutorService customFixedThreadPool,
                              ForkJoinPool customForkJoinPool,
                              ParserMetrics metrics) {
        this.productRepository = productRepository;
        this.customFixedThreadPool = customFixedThreadPool;
        this.customForkJoinPool = customForkJoinPool;
        this.metrics = metrics;
    }

    private final ConcurrentHashMap<String, Product> processingCache = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<String> processedUrls = new CopyOnWriteArrayList<>();

    public List<Product> parseUrls(List<String> urls) {
        log.info("Начало парсинга {} URL", urls.size());

        metrics.incrementTotalUrls(urls.size());

        List<Future<Product>> futures = new ArrayList<>();
        List<Product> results = new CopyOnWriteArrayList<>();

        for (String url : urls) {
            if (!processedUrls.contains(url)) {
                Future<Product> future = customFixedThreadPool.submit(new PriceParser(url));
                futures.add(future);
                processedUrls.add(url);
            }
        }

        for (Future<Product> future : futures) {
            try {
                Timer.Sample sample = metrics.startTimer();
                Product product = future.get(30, TimeUnit.SECONDS);
                metrics.stopTimer(sample);
                metrics.incrementSuccess();

                results.add(product);
                processingCache.put(product.getUrl(), product);
                productRepository.save(product);

                log.info("Успешно спарсили: {}", product.getTitle());

            } catch (TimeoutException e) {
                metrics.incrementError();
                log.error("Таймаут при парсинге");
            } catch (Exception e) {
                metrics.incrementError();
                log.error("Ошибка при получении результата парсинга", e);
            }
        }

        log.info("Парсинг завершен. Получено {} продуктов", results.size());
        return results;
    }

    public List<Product> filterAndSortProducts(String keyword, Double minPrice, Double maxPrice, String sortBy) {
        log.info("Фильтрация и сортировка продуктов");

        return customForkJoinPool.submit(() ->
                productRepository.findAll()
                        .parallelStream()
                        .filter(product ->
                                (keyword == null || product.getTitle().toLowerCase().contains(keyword.toLowerCase())) &&
                                        (minPrice == null || product.getPrice() >= minPrice) &&
                                        (maxPrice == null || product.getPrice() <= maxPrice)
                        )
                        .sorted((p1, p2) -> {
                            if ("price".equals(sortBy)) {
                                return p1.getPrice().compareTo(p2.getPrice());
                            } else if ("date".equals(sortBy)) {
                                return p1.getParsedAt().compareTo(p2.getParsedAt());
                            }
                            return p1.getTitle().compareTo(p2.getTitle());
                        })
                        .collect(Collectors.toList())
        ).join();
    }

    @Scheduled(fixedDelay = 600000)
    public void scheduledParsing() {
        log.info("Запуск scheduled парсинга в {}", LocalDateTime.now());

        List<String> defaultUrls = List.of(
                "https://example.com/product1",
                "https://example.com/product2"
        );

        parseUrls(defaultUrls);
    }

    public String getStatistics() {
        long totalProducts = productRepository.count();
        double avgPrice = productRepository.findAll()
                .stream()
                .mapToDouble(Product::getPrice)
                .average()
                .orElse(0.0);

        return String.format("Всего продуктов: %d, Средняя цена: %.2f", totalProducts, avgPrice);
    }
}