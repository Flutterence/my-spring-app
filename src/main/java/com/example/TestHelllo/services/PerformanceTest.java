package com.example.TestHelllo.services;

import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
public class PerformanceTest {

    private final String syncDir = "D:/Development/Java/my-spring-app-main/data-perf-sync";
    private final String callbackDir = "D:/Development/Java/my-spring-app-main/data-perf-callback";
    private final String promiseDir = "D:/Development/Java/my-spring-app-main/data-perf-promise";
    private static final int OPERATIONS_COUNT = 100;

    public PerformanceTest() {}

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(syncDir));
            Files.createDirectories(Paths.get(callbackDir));
            Files.createDirectories(Paths.get(promiseDir));
            System.out.println("Созданы директории для теста производительности");
        } catch (IOException e) {
            System.err.println("Ошибка создания директорий: " + e.getMessage());
        }
    }

    // ============================
    // 1. СИНХРОННЫЙ ТЕСТ
    // ============================
    public long testSync() {
        long start = System.currentTimeMillis();
        for (int i = 0; i < OPERATIONS_COUNT; i++) {
            try {
                String filename = "file_" + i + ".txt";
                Path filePath = Paths.get(syncDir, filename);
                Files.writeString(filePath, "Синхронное содержимое " + i);
                String content = Files.readString(filePath);
                Files.delete(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return System.currentTimeMillis() - start;
    }

    // ============================
    // 2. ТЕСТ С КОЛБЭКАМИ
    // ============================
    public long testCallbacks() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(OPERATIONS_COUNT);
        long start = System.currentTimeMillis();
        for (int i = 0; i < OPERATIONS_COUNT; i++) {
            String filename = "file_" + i + ".txt";
            Path filePath = Paths.get(callbackDir, filename);
            String content = "Содержимое колбэка " + i;
            // Запускаем в отдельном потоке (имитация асинхронности)
            CompletableFuture.runAsync(() -> {
                try {
                    Files.writeString(filePath, content);
                    String readContent = Files.readString(filePath);
                    Files.delete(filePath);
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }
        // Ждём завершения всех операций
        latch.await();
        return System.currentTimeMillis() - start;
    }

    // ============================
    // 3. ТЕСТ С ПРОМИСАМИ
    // ============================
    public long testPromises() throws InterruptedException, ExecutionException {
        long start = System.currentTimeMillis();
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 0; i < OPERATIONS_COUNT; i++) {
            String filename = "file_" + i + ".txt";
            Path filePath = Paths.get(promiseDir, filename);
            String content = "Содержимое промиса " + i;
            CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> {
                try {
                    Files.writeString(filePath, content);
                    return Files.readString(filePath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).thenAccept(readContent -> {
                try {
                    Files.delete(filePath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            futures.add(future);
        }
        // Ждём завершения всех промисов
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return System.currentTimeMillis() - start;
    }

    // ============================
    // ЗАПУСК ВСЕХ ТЕСТОВ
    // ============================
    public String runAllTests() {
        System.out.println("\n=== ТЕСТ ПРОИЗВОДИТЕЛЬНОСТИ ===\n");
        System.out.println("Количество операций: " + OPERATIONS_COUNT);
        System.out.println("Каждая операция: создать файл → прочитать файл → удалить файл\n");

        // 1. Синхронный тест
        System.out.println("1. Тестирование СИНХРОННЫХ операций...");
        long syncTime = testSync();
        System.out.println("   Синхронное время: " + syncTime + " мс\n");

        // 2. Тест с колбэками
        System.out.println("2. Тестирование КОЛБЭК операций...");
        try {
            long callbackTime = testCallbacks();
            System.out.println("   Время колбэков: " + callbackTime + " мс\n");
        } catch (InterruptedException e) {
            System.err.println("   Тест колбэков прерван");
            Thread.currentThread().interrupt();
        }

        // 3. Тест с промисами
        System.out.println("3. Тестирование ПРОМИС операций...");
        try {
            long promiseTime = testPromises();
            System.out.println("   Время промисов: " + promiseTime + " мс\n");
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("   Ошибка теста промисов: " + e.getMessage());
        }

        // Итоговая таблица
        System.out.println("=== СВОДКА РЕЗУЛЬТАТОВ ===");
        System.out.println("Синхронно:  " + syncTime + " мс");
        System.out.println("Колбэки:    см. выше мс");
        System.out.println("Промисы:    см. выше мс");
        System.out.println("\nТест производительности завершён!");
        return "Тест производительности завершён. Проверьте консоль!";
    }
}