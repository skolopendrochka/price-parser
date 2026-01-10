package com.example.price_parser.dto;

import java.util.List;

public class ParseRequest {
    private List<String> urls;

    // Конструкторы
    public ParseRequest() {
    }

    public ParseRequest(List<String> urls) {
        this.urls = urls;
    }

    // Геттеры и сеттеры
    public List<String> getUrls() {
        return urls;
    }

    public void setUrls(List<String> urls) {
        this.urls = urls;
    }
}