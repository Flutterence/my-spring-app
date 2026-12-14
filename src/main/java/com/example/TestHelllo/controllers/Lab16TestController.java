package com.example.TestHelllo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
public class Lab16TestController {


    @GetMapping("/error")
    public String errorEndpoint() {
        throw new RuntimeException("Тестовое синхронное исключение для проверки middleware");
    }


    @GetMapping("/async-error")
    public CompletableFuture<String> asyncErrorEndpoint() {
        return CompletableFuture.supplyAsync(() -> {

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("Тестовое асинхронное исключение");
        });
    }
}