# Многопоточный Парсер Цен 

### 1. Запуск проекта:
- Откройте `PriceParserApplication.java` в IntelliJ IDEA
- Нажмите зеленую стрелку запуска (Run)
- Дождитесь сообщения: `Started PriceParserApplication in X.XXX seconds`

### 2. Проверка работы:
- Откройте браузер: http://localhost:8080/api/answer
- Должен отобразиться текст: "Парсер цен работает! Используйте /api/parse для запуска парсинга"

### 3. Тестирование парсинга:
#### Через веб-интерфейс:
1. http://localhost:8080
2. Введите URL (каждый с новой строки):
https://example.com/product1
https://example.com/product2
3. Нажмите "Запустить парсинг"

#### Через REST API (Postman/curl):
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

