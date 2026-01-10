package com.example.price_parser.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String siteName;

    @Column(nullable = false)
    private LocalDateTime parsedAt;

    @Column(nullable = false)
    private LocalDateTime publishedDate;

    // Конструкторы
    public Product() {}

    public Product(Long id, String title, String description, Double price,
                   String url, String siteName, LocalDateTime parsedAt,
                   LocalDateTime publishedDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.url = url;
        this.siteName = siteName;
        this.parsedAt = parsedAt;
        this.publishedDate = publishedDate;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }

    public LocalDateTime getParsedAt() { return parsedAt; }
    public void setParsedAt(LocalDateTime parsedAt) { this.parsedAt = parsedAt; }

    public LocalDateTime getPublishedDate() { return publishedDate; }
    public void setPublishedDate(LocalDateTime publishedDate) { this.publishedDate = publishedDate; }

    @PrePersist
    protected void onCreate() {
        parsedAt = LocalDateTime.now();
    }
}