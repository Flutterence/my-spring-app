package com.example.TestHelllo.controllers;

import com.example.TestHelllo.events.EventBus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class EventBusMetricsController {

    private final EventBus eventBus;

    public EventBusMetricsController(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        eventBus.emit("request", "/metrics");
        return eventBus.getMetrics();
    }
}