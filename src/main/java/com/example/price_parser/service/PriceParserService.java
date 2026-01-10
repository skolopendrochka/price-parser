package com.example.price_parser.service;

import com.example.price_parser.model.Product;
import com.example.price_parser.parser.PriceParser;
import com.example.price_parser.repository.ProductRepository;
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

    // Конструктор
    public PriceParserService(ProductRepository productRepository,
                              ExecutorService customFixedThreadPool,
                              ForkJoinPool customForkJoinPool) {
        this.productRepository = productRepository;
        this.customFixedThreadPool = customFixedThreadPool;
        this.customForkJoinPool = customForkJoinPool;
    }

    // Потокобезопасные структуры данных
    private final ConcurrentHashMap<String, Product> processingCache = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<String> processedUrls = new CopyOnWriteArrayList<>();

    /**
     * Метод для парсинга списка URL с использованием ExecutorService
     */
    public List<Product> parseUrls(List<String> urls) {
        log.info("Начало парсинга {} URL", urls.size());

        List<Future<Product>> futures = new ArrayList<>();
        List<Product> results = new CopyOnWriteArrayList<>();

        // Отправляем задачи на выполнение в пул потоков
        for (String url : urls) {
            if (!processedUrls.contains(url)) {
                // ВАЖНО: создаем PriceParser с URL
                Future<Product> future = customFixedThreadPool.submit(new PriceParser(url));
                futures.add(future);
                processedUrls.add(url);
            }
        }

        // Собираем результаты
        for (Future<Product> future : futures) {
            try {
                Product product = future.get(30, TimeUnit.SECONDS);
                results.add(product);
                processingCache.put(product.getUrl(), product);
                productRepository.save(product);
            } catch (TimeoutException e) {
                log.error("Таймаут при парсинге");
            } catch (Exception e) {
                log.error("Ошибка при получении результата парсинга", e);
            }
        }

        log.info("Парсинг завершен. Получено {} продуктов", results.size());
        return results;
    }

    /**
     * Метод для фильтрации и сортировки с использованием Parallel Stream
     */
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

    /**
     * Запуск по расписанию - парсинг каждые 10 минут
     */
    @Scheduled(fixedDelay = 600000) // 10 минут
    public void scheduledParsing() {
        log.info("Запуск scheduled парсинга в {}", LocalDateTime.now());

        // Здесь можно добавить URL для регулярного парсинга
        List<String> defaultUrls = List.of(
                "https://example.com/product1",
                "https://example.com/product2"
        );

        parseUrls(defaultUrls);
    }

    /**
     * Получение статистики
     */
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