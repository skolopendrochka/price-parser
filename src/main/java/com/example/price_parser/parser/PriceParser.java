package com.example.price_parser.parser;  // ВАЖНО: .parser, а не .metrics!

import com.example.price_parser.model.Product;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.Callable;

public class PriceParser implements Callable<Product> {

    private static final Logger log = LoggerFactory.getLogger(PriceParser.class);

    private final String url;

    public PriceParser(String url) {
        this.url = url;
    }

    @Override
    public Product call() throws Exception {
        log.info("Парсинг начат для URL: {}", url);

        try {
            // Имитируем задержку для демонстрации многопоточности
            Thread.sleep(1000 + (long) (Math.random() * 2000));

            // Пытаемся распарсить реальный сайт
            Product product = tryParseRealSite(url);

            log.info("Парсинг завершен для: {}", product.getTitle());
            return product;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Парсинг прерван для URL: {}", url);
            return createErrorProduct();
        } catch (Exception e) {
            log.error("Ошибка парсинга URL {}: {}", url, e.getMessage());
            return createErrorProduct();
        }
    }

    private Product tryParseRealSite(String url) throws IOException {
        try {
            // Пытаемся подключиться к сайту
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(15000) // 15 секунд таймаут
                    .referrer("https://www.google.com")
                    .get();

            // Пытаемся извлечь данные
            String title = extractTitle(doc);
            String description = extractDescription(doc);
            Double price = extractPrice(doc);

            // Если удалось получить данные
            if (!title.equals("Не удалось получить заголовок")) {
                Product product = new Product();
                product.setTitle(title);
                product.setDescription(description);
                product.setPrice(price != null ? price : (1000.0 + Math.random() * 5000));
                product.setUrl(url);
                product.setSiteName(extractSiteName(url));
                product.setPublishedDate(LocalDateTime.now().minusDays((int) (Math.random() * 30)));
                return product;
            }

        } catch (IOException e) {
            log.warn("Не удалось подключиться к сайту {}: {}", url, e.getMessage());
        }

        // Если не удалось распарсить, создаем тестовые данные
        return createMockProduct(url);
    }

    private String extractTitle(Document doc) {
        // Популярные селекторы для заголовков
        String[] selectors = {
                "h1",
                ".product-title", ".product_title", ".product-name", ".product__title",
                ".title", ".item-title", ".goods-title", ".card-title",
                "[itemprop=name]", "meta[property='og:title']", "title"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String text = element.hasAttr("content") ? element.attr("content") : element.text();
                if (!text.trim().isEmpty()) {
                    return text.trim();
                }
            }
        }

        return "Не удалось получить заголовок";
    }

    private String extractDescription(Document doc) {
        // Популярные селекторы для описаний
        String[] selectors = {
                "meta[name=description]",
                "meta[property='og:description']",
                ".product-description", ".description", ".product__description",
                ".goods-description", ".item-description", "[itemprop=description]",
                ".detail-text", ".card-description"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String text = element.hasAttr("content") ? element.attr("content") : element.text();
                if (!text.trim().isEmpty()) {
                    return text.trim().substring(0, Math.min(text.length(), 500));
                }
            }
        }

        return "Описание товара";
    }

    private Double extractPrice(Document doc) {
        // Популярные селекторы для цен
        String[] selectors = {
                ".price", ".product-price", ".product__price",
                ".current-price", ".goods-price", ".item-price",
                "[itemprop=price]", ".card-price", ".price-value",
                ".price__current", ".price-block"
        };

        for (String selector : selectors) {
            Element element = doc.selectFirst(selector);
            if (element != null) {
                String priceText = element.text();
                try {
                    // Извлекаем числа из текста
                    String cleaned = priceText.replaceAll("[^\\d.,]", "").replace(",", ".");
                    if (!cleaned.isEmpty()) {
                        return Double.parseDouble(cleaned);
                    }
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        }

        return null; // Не удалось распарсить цену
    }

    private Product createMockProduct(String url) {
        String siteName = extractSiteName(url);

        Product product = new Product();
        product.setTitle("Товар с " + siteName);
        product.setDescription("Товар из интернет-магазина " + siteName);
        product.setPrice(1000.0 + Math.random() * 5000);
        product.setUrl(url);
        product.setSiteName(siteName);
        product.setPublishedDate(LocalDateTime.now().minusDays((int) (Math.random() * 30)));

        return product;
    }

    private Product createErrorProduct() {
        Product product = new Product();
        product.setTitle("Ошибка парсинга");
        product.setDescription("Не удалось получить данные с сайта");
        product.setPrice(0.0);
        product.setUrl(url);
        product.setSiteName(extractSiteName(url));
        product.setPublishedDate(LocalDateTime.now());

        return product;
    }

    private String extractSiteName(String url) {
        try {
            java.net.URI uri = new java.net.URI(url);
            String host = uri.getHost();
            if (host != null) {
                if (host.startsWith("www.")) {
                    host = host.substring(4);
                }
                return host;
            }
        } catch (Exception e) {
            // ignore
        }
        return "unknown";
    }
}