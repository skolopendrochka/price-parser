package com.example.price_parser.controller;

import com.example.price_parser.dto.ParseRequest;
import com.example.price_parser.model.Product;
import com.example.price_parser.service.PriceParserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class WebController {

    private final PriceParserService parserService;

    public WebController(PriceParserService parserService) {
        this.parserService = parserService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("request", new ParseRequest());
        model.addAttribute("products", new ArrayList<Product>());
        model.addAttribute("statistics", parserService.getStatistics());
        return "index";
    }

    @PostMapping("/parse")
    public String parseUrls(@ModelAttribute ParseRequest request, Model model) {
        List<Product> products = parserService.parseUrls(request.getUrls());
        model.addAttribute("request", request);
        model.addAttribute("products", products);
        model.addAttribute("statistics", parserService.getStatistics());
        return "index";
    }
}