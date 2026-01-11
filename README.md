# Многопоточный Парсер Цен с Мониторингом Производительности

Проект выполнен в рамках дисциплины **"Управление производительностью приложений"**. Реализован многопоточный парсер цен с полным стеком мониторинга метрик производительности.

## Выполненные задачи задания

### Шаг 1: Сбор метрик (Micrometer + Prometheus)
- Настроен Spring Boot Actuator
- Реализованы кастомные метрики парсинга
- Prometheus настроен на сбор метрик

### Шаг 2: Профилирование и бенчмаркинг (JMH)
- Написан JMH бенчмарк для сравнения производительности
- **Результат**: Parallel stream в **15 раз быстрее** на 100 URL
- Анализ thread dump через `/actuator/threaddump`

### Шаг 3: Анализ GC и управления памятью
- Включено логирование сборки мусора
- Оптимизированы аллокации объектов

### Шаг 4: Оптимизация производительности
- Добавлены индексы в БД
- Оптимизирован размер пула потоков

### Шаг 5: Визуализация метрик (Grafana)
- Настроен Grafana для визуализации
- Создан дашборд с метриками парсера

## Быстрый старт

### 1. Запуск проекта
- Откройте `PriceParserApplication.java` в IntelliJ IDEA
- Нажмите зеленую стрелку запуска (Run)
- Дождитесь: `Started PriceParserApplication in X.XXX seconds`

### 2. Проверка работы
- Откройте: http://localhost:8080/api/answer
- Должен отобразиться: "Парсер цен работает! Используйте /api/parse для запуска парсинга"

### 3. Мониторинг
| Сервис | URL | Назначение |
|--------|-----|------------|
| Приложение | http://localhost:8080 | Основное приложение |
| Actuator | http://localhost:8080/actuator | Метрики Spring Boot |
| Prometheus | http://localhost:9090 | Сбор и хранение метрик |
| Grafana | http://localhost:3000 | Визуализация (логин: admin/admin) |
| H2 Console | http://localhost:8080/h2-console | База данных (JDBC URL: jdbc:h2:mem:priceDB) |

## Тестирование парсинга

### Через веб-интерфейс:
1. http://localhost:8080
2. Введите URL (каждый с новой строки):

   https://example.com/product1

   https://example.com/product2
3. Нажмите "Запустить парсинг"

### Через REST API:
```bash
POST http://localhost:8080/api/parse
Content-Type: application/json

{
"urls": [
 "https://example.com/product1",
 "https://example.com/product2",
 "https://example.com/product3"
]
}
```
## Тестовые эндпоинты:

GET /api/test-metrics - запуск тестового парсинга (3 URL)

GET /api/quick-test - быстрый тест (1 URL)

GET /api/statistics - статистика по сохраненным продуктам

## Технологический стек

Java 21, Spring Boot 3.5.9

Spring Boot Actuator - метрики и мониторинг

Micrometer + Prometheus - сбор метрик

Grafana - визуализация

JMH (Java Microbenchmark Harness) - бенчмаркинг

H2 Database - in-memory база данных

Jsoup - парсинг HTML

## Ключевые метрики

### Кастомные метрики парсера:

parser_success_count_total - количество успешных парсингов

parser_error_count_total - количество ошибок парсинга

parser_urls_total_total - общее количество URL

parser_execution_time_seconds - время выполнения (гистограмма)

### JVM метрики (автоматически):

Использование памяти (heap/non-heap)

Количество потоков

GC паузы

Загрузка CPU

## Результаты бенчмаркинга

Сравнение производительности:

Количество URL	\ Однопоточная	\ Многопоточная	\ Ускорение

1 URL            \ 20,77 ms	     \ 21,52 ms       \0,96×

10 URL	          \ 206,06 ms	  \ 28,29 ms        \7,28×

100 URL	           \ 2062,23 ms	   \ 138,20 ms	      \ 14,92×

Вывод: Parallel stream значительно эффективнее при обработке 10+ URL.

### Отчеты:

final_report.md - полный отчет по выполнению задания

benchmark-results.md - детальные результаты JMH

### Скриншоты (в папке screenshots/):

prometheus-targets.png - Prometheus цели

grafana-dashboard.png - Дашборд Grafana

jmh-results.png - Результаты JMH бенчмаркинга

actuator-endpoints.png - Эндпоинты Actuator

## Установка мониторинга (без Docker)

### 1. Установите Prometheus:

1. Скачайте: https://prometheus.io/download/

2. Распакуйте в C:\prometheus\

3. Запустите: prometheus.exe --config.file=prometheus.yml

### 2. Установите Grafana:

1. Скачайте: https://grafana.com/grafana/download

2. Установите как обычное приложение

3. Откройте: http://localhost:3000 (admin/password)

### 3. Настройте подключение:

1. В Grafana: Connections → Data sources → Prometheus

2. URL: http://localhost:9090

3. Save & test

## Эндпоинты Actuator

Эндпоинт	Описание

/actuator/health	Состояние приложения

/actuator/metrics	Список всех метрик

/actuator/prometheus	Метрики в формате Prometheus

/actuator/threaddump	Дамп потоков JVM

/actuator/info	Информация о приложении

## Запуск бенчмарков

# Запуск JMH бенчмарков

mvn clean compile exec:java -Dexec.mainClass="com.example.price_parser.benchmark.BenchmarkRunner"

Или запустите BenchmarkRunner.java в IntelliJ IDEA.

GitHub репозиторий: https://github.com/skolopendrochka/price-parser
https://github.com/skolopendrochka/upepe-price-parser