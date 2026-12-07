package com.example.TestHelllo.controllers;

import com.example.TestHelllo.services.FileManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FileOperationsController {

    private final FileManager fileManager;

    public FileOperationsController(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    @GetMapping("/test-callbacks")
    public String testCallbacks() {
        System.out.println("1.Создание файла");
        fileManager.createFile("test1.txt", "Hello, World!", (err, filePath) -> {
            if (err != null) {
                System.out.println("Ошибка создания: " + err.getMessage());
                return;
            }
            System.out.println("Файл создан: " + filePath);

            System.out.println("2.Чтение файла");
            fileManager.readFile("test1.txt", (err2, content) -> {
                if (err2 != null) {
                    System.out.println("Ошибка чтения: " + err2.getMessage());
                    return;
                }
                System.out.println("Содержимое:" + content);

                System.out.println("3.Получение статистики");
                fileManager.getFileStats("test1.txt", (err3, stats) -> {
                    if (err3 != null) {
                        System.out.println("Ошибка статистики: " + err3.getMessage());
                        return;
                    }
                    System.out.println("Статистика:");
                    System.out.println("  Размер: " + stats.getSize() + " байт");
                    System.out.println("  Создан: " + stats.getCreated());
                    System.out.println("  Изменён: " + stats.getModified());

                    System.out.println("4. Создание второго файла");
                    fileManager.createFile("test2.txt", "Second file for demonstration", (err4, filePath2) -> {
                        if (err4 != null) {
                            System.out.println("Ошибка создания второго файла: " + err4.getMessage());
                            return;
                        }
                        System.out.println("Второй файл создан: " + filePath2);

                        System.out.println("5. Список файлов.");
                        fileManager.listFiles((err5, files) -> {
                            if (err5 != null) {
                                System.out.println("Ошибка списка: " + err5.getMessage());
                                return;
                            }
                            System.out.println("Файлы в директории:");
                            for (String file : files) {
                                System.out.println(file);
                            }

                            System.out.println("6. Очистка");
                            fileManager.deleteFile("test1.txt", (err6, result) -> {
                                if (err6 != null) {
                                    System.out.println("Ошибка удаления test1.txt: " + err6.getMessage());
                                    return;
                                }
                                System.out.println("test1.txt удалён");

                                fileManager.deleteFile("test2.txt", (err7, result2) -> {
                                    if (err7 != null) {
                                        System.out.println("Ошибка удаления test2.txt: " + err7.getMessage());
                                        return;
                                    }
                                    System.out.println("test2.txt удалён");
                                    System.out.println("Все операции завершены!");
                                });
                            });
                        });
                    });
                });
            });
        });

        return "Тест колбэков запущен. Проверьте консоль";
    }
}