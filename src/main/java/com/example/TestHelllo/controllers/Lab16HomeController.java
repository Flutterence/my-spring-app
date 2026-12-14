package com.example.TestHelllo.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
public class Lab16HomeController {

    private static final String STUDENT_NAME = "Жишко Глеб Валерьевич";
    private static final String GROUP = "477";

    @GetMapping(value = "/", produces = "text/html;charset=UTF-8")
    public String homePage() {
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return "<!DOCTYPE html>\n" +
                "<html lang=\"ru\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Лабораторная работа №16</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>Лабораторная работа №16</h1>\n" +
                "        <p>Исследование методов создания простого сервера с использованием фреймворка Express.js (адаптация на Spring Boot)</p>\n" +
                "        <div class=\"info\">\n" +
                "            <p><strong>Группа:</strong> " + GROUP + "</p>\n" +
                "            <p><strong>Текущая дата и время:</strong> " + dateTime + "</p>\n" +
                "        </div>\n" +
                "        <p class=\"welcome\">Добро пожаловать на сервер!</p>\n" +
                "        <h2>Список доступных маршрутов:</h2>\n" +
                "        <div class=\"routes\">\n" +
                "            <a href=\"/\">/ — Главная страница</a>\n" +
                "            <a href=\"/about\">/about — Информация о разработчике</a>\n" +
                "            <a href=\"/contacts\">/contacts — Контактная информация</a>\n" +
                "            <a href=\"/api/books\">/api/books — REST API книг (Задание 2)</a>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }


    @GetMapping(value = "/about", produces = "text/html;charset=UTF-8")
    public String aboutPage() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"ru\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>О разработчике</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>О разработчике</h1>\n" +
                "        <div class=\"info\">\n" +
                "            <p><strong>ФИО:</strong> " + STUDENT_NAME + "</p>\n" +
                "            <p><strong>Группа:</strong> " + GROUP + "</p>\n" +
                "            <p><strong>Лабораторная работа:</strong> №16</p>\n" +
                "            <p><strong>Тема:</strong> Исследование методов создания простого сервера с использованием фреймворка Express.js</p>\n" +
                "            <p><strong>Технологии:</strong> Java, Spring Boot (адаптация под Node.js/Express.js)</p>\n" +
                "        </div>\n" +
                "        <p><a href=\"/\">← Вернуться на главную</a></p>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }


    @GetMapping(value = "/contacts", produces = "text/html;charset=UTF-8")
    public String contactsPage() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"ru\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Контакты</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>Контактная информация</h1>\n" +
                "        <div class=\"info\">\n" +
                "            <p><strong>Студент:</strong> " + STUDENT_NAME + "</p>\n" +
                "            <p><strong>Группа:</strong> " + GROUP + "</p>\n" +
                "            <p><strong>GitHub:</strong> github.com/zhiszko</p>\n" +
                "        </div>\n" +
                "        <p><a href=\"/\">← Вернуться на главную</a></p>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}