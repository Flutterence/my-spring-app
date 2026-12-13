package com.example.TestHelllo.events;


import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class EventBus extends EventEmitter {

    @FunctionalInterface
    public interface WildcardListener {
        void handle(String event, Object[] args);
    }

    private static final Set<String> SYSTEM_EVENTS = Set.of("newListener", "removeListener", "error");

    private final Map<String, AtomicInteger> metrics = new ConcurrentHashMap<>();
    private final List<WildcardListener> wildcardListeners = new CopyOnWriteArrayList<>();
    private int totalEvents = 0;

    @Override
    public boolean emit(String event, Object... args) {
        boolean isSystem = SYSTEM_EVENTS.contains(event);

        if (!isSystem) {
            totalEvents++;
            metrics.computeIfAbsent(event, k -> new AtomicInteger(0)).incrementAndGet();

            for (WildcardListener listener : wildcardListeners) {
                try {
                    listener.handle(event, args);
                } catch (Exception e) {
                    System.err.println("Ошибка в wildcard-слушателе: " + e.getMessage());
                }
            }
        }

        return super.emit(event, args);
    }

    @Override
    public EventEmitter on(String event, EventListener listener) {
        listeners.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(listener);
        return this;
    }

    public EventBus onAny(WildcardListener listener) {
        wildcardListeners.add(listener);
        return this;
    }

    public Map<String, Object> getMetrics() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("group", "477");
        result.put("student", "Жишко Глеб Валерьевич");

        Map<String, Integer> eventsMap = new LinkedHashMap<>();
        metrics.forEach((k, v) -> eventsMap.put(k, v.get()));
        result.put("events", eventsMap);
        result.put("total", totalEvents);
        result.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return result;
    }
}