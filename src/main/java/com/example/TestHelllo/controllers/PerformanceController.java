package com.example.TestHelllo.controllers;

import com.example.TestHelllo.services.PerformanceTest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PerformanceController {

    private final PerformanceTest performanceTest;

    public PerformanceController(PerformanceTest performanceTest) {
        this.performanceTest = performanceTest;
    }

    @GetMapping("/test-performance")
    public String testPerformance() {
        return performanceTest.runAllTests();
    }
}