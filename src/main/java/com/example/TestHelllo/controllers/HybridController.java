package com.example.TestHelllo.controllers;

import com.example.TestHelllo.services.HybridFileManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HybridController {

    private final HybridFileManager hybridManager;

    public HybridController(HybridFileManager hybridManager) {
        this.hybridManager = hybridManager;
    }

    @GetMapping("/test-hybrid")
    public String testHybrid() {

        System.out.println("Конвертация колбэк -> промис");
        System.out.println("1.Создание файла в стиле колбэка,но с возвратом промиса");
        hybridManager.createFileAsPromise("hybrid1.txt", "Hello from hybrid!")
                .thenAccept(path -> {
                    System.out.println("Файл создан: " + path);

                    System.out.println("Конвертация промис -> колбэк");
                    System.out.println("2.Чтение файла в стиле промиса,но с использованием колбэка");
                    hybridManager.readFileAsCallback("hybrid1.txt", (err, content) -> {
                        if (err != null) {
                            System.out.println("Ошибка: " + err.getMessage());
                            return;
                        }
                        System.out.println("Содержимое: " + content);

                        System.out.println("Обработка ошибок в стиле промисов");
                        System.out.println("3. Попытка чтения несуществующего файла");
                        hybridManager.readFileSafe("nonexistent.txt")
                                .thenAccept(result -> {
                                    System.out.println("Получен результат: " + result);

                                    System.out.println("Обработка ошибок в стиле колбэков");
                                    System.out.println("4.Попытка чтения несуществующего файла через колбэк");
                                    hybridManager.readFileSafeCallback("nonexistent.txt", (err2, content2) -> {
                                        System.out.println(" Получен результат (с запасным значением): " + content2);

                                        System.out.println("Очистка");
                                        System.out.println("5. Удаление файла");
                                        hybridManager.deleteFilePromise("hybrid1.txt")
                                                .thenRun(() -> {
                                                    System.out.println("hybrid1.txt удалён");
                                                    System.out.println("Все гибридные операции завершены!");
                                                    System.out.println("Оба стиля работают без проблем!");
                                                })
                                                .exceptionally(err3 -> {
                                                    System.err.println("Ошибка очистки: " + err3.getMessage());
                                                    return null;
                                                });
                                    });
                                })
                                .exceptionally(err3 -> {
                                    System.err.println("Ошибка: " + err3.getMessage());
                                    return null;
                                });
                    });
                })
                .exceptionally(err -> {
                    System.err.println("Ошибка: " + err.getMessage());
                    return null;
                });

        return "Тест гибрида запущен. Проверьте консоль!";
    }
}