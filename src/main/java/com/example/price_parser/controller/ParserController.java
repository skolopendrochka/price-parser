package com.example.price_parser.controller;

import com.example.price_parser.dto.ParseRequest;
import com.example.price_parser.model.Product;
import com.example.price_parser.service.PriceParserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ParserController {

    private final PriceParserService parserService;

    public ParserController(PriceParserService parserService) {
        this.parserService = parserService;
    }

    /**
     * Эндпоинт для запуска парсинга
     */
    @PostMapping("/parse")
    public ResponseEntity<List<Product>> parseUrls(@RequestBody ParseRequest request) {
        List<Product> products = parserService.parseUrls(request.getUrls());
        return ResponseEntity.ok(products);
    }

    /**
     * Эндпоинт для получения результатов с фильтрацией
     */
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "title") String sortBy) {

        List<Product> products = parserService.filterAndSortProducts(keyword, minPrice, maxPrice, sortBy);
        return ResponseEntity.ok(products);
    }

    /**
     * Эндпоинт для получения статистики
     */
    @GetMapping("/statistics")
    public ResponseEntity<String> getStatistics() {
        return ResponseEntity.ok(parserService.getStatistics());
    }

    /**
     * Эндпоинт для тестирования (как в задании /answer)
     */
    @GetMapping("/answer")
    public ResponseEntity<String> getAnswer() {
        return ResponseEntity.ok("Парсер цен работает! Используйте /api/parse для запуска парсинга");
    }
}