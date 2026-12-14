package com.example.TestHelllo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
public class HomeController {

    @GetMapping(value = "/lab15", produces = "text/html;charset=UTF-8")
    public String homePage() {
        String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return "<!DOCTYPE html>\n" +
                "<html lang=\"ru\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Лабораторная работа №15</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>Лабораторная работа №15</h1>\n" +
                "        <p>Исследование методов создания простого сервера (Spring Boot)</p>\n" +
                "        <div class=\"info\">\n" +
                "            <p><strong>Студент:</strong> Жишко Глеб Валерьевич</p>\n" +
                "            <p><strong>Группа:</strong> 477</p>\n" +
                "            <p><strong>Вариант:</strong> 8</p>\n" +
                "            <p><strong>Текущая дата и время:</strong> " + currentDateTime + "</p>\n" +
                "        </div>\n" +
                "        <p>Добро пожаловать на сервер!</p>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}