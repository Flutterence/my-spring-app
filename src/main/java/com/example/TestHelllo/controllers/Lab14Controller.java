package com.example.TestHelllo.controllers;

import com.example.TestHelllo.services.Lab14Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Lab14Controller {

    private final Lab14Service lab14Service;

    public Lab14Controller(Lab14Service lab14Service) {
        this.lab14Service = lab14Service;
    }

    @GetMapping("/lr14/task1")
    public String task1() {
        lab14Service.task1();
        return "Задание 1 выполнено. Проверь консоль и папку lr14_data.";
    }

    @GetMapping("/lr14/task2")
    public String task2() {
        lab14Service.task2();
        return "Задание 2 выполнено. Проверь консоль.";
    }

    @GetMapping("/lr14/task3")
    public String task3() {
        lab14Service.task3();
        return "Задание 3 выполнено. Проверь консоль и report_8.json.";
    }

    @GetMapping("/lr14/task4")
    public String task4() {
        lab14Service.task4();
        return "Задание 4 выполнено. Проверь консоль и processed_8.txt.";
    }

    @GetMapping("/lr14/task5")
    public String task5() {
        lab14Service.task5();
        return "Задание 5 выполнено. Проверь консоль и sync_report_8.txt.";
    }

    @GetMapping("/lr14/all")
    public String all() {
        lab14Service.task1();
        lab14Service.task2();
        lab14Service.task3();
        lab14Service.task4();
        lab14Service.task5();
        return "Все задания ЛР 14 выполнены!";
    }
}