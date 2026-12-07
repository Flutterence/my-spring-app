package com.example.TestHelllo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "Доступ разрешён! Вы авторизованы.";
    }

    @GetMapping("/errorLab15")
    public String errorEndpoint() {
        throw new RuntimeException("Тестовое исключение для проверки middleware");
    }
}