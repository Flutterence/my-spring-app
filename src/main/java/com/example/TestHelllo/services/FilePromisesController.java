package com.example.TestHelllo.services;

import com.example.TestHelllo.services.FileManagerPromises;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class FilePromisesController {

    private final FileManagerPromises fileManager;

    public FilePromisesController(FileManagerPromises fileManager) {
        this.fileManager = fileManager;
    }

    @GetMapping("/test-promises")
    public String testPromises() {
        fileManager.createFile("test1.txt", "Hello from promises!")
                .thenCompose(filePath -> {
                    System.out.println("1. Файл создан: " + filePath);
                    System.out.println("2. Чтение файла");
                    return fileManager.readFile("test1.txt");
                })
                .thenCompose(content -> {
                    System.out.println("Содержимое: " + content);
                    System.out.println("3. Получение статистики");
                    return fileManager.getFileStats("test1.txt");
                })
                .thenCompose(stats -> {
                    System.out.println("Статистика:");
                    System.out.println("Размер: " + stats.getSize() + " байт");
                    System.out.println("Создан: " + stats.getCreated());
                    System.out.println("Изменён: " + stats.getModified());
                    System.out.println("4. Создание нескольких файлов параллельно...");
                    List<Map<String, String>> files = new ArrayList<>();
                    files.add(Map.of("filename", "test2.txt", "content", "Second file"));
                    files.add(Map.of("filename", "test3.txt", "content", "Third file"));
                    files.add(Map.of("filename", "test4.txt", "content", "Fourth file"));
                    return fileManager.createMultipleFiles(files);
                })
                .thenCompose(paths -> {
                    System.out.println("   Создано файлов: " + paths.size());
                    paths.forEach(p -> System.out.println("   - " + p));
                    System.out.println("5. Список файлов");
                    return fileManager.listFiles();
                })
                .thenCompose(fileList -> {
                    System.out.println("   Найдено файлов: " + fileList.size());
                    fileList.forEach(f -> System.out.println("   - " + f));
                    System.out.println("6. Чтение нескольких файлов параллельно");
                    return fileManager.readMultipleFiles(fileList);
                })
                .thenAccept(contents -> {
                    System.out.println("   Содержимое файлов:");
                    contents.forEach((name, content) ->
                            System.out.println("   - " + name + ": " + content));
                    System.out.println("7. Очистка");
                    fileManager.deleteFile("test1.txt")
                            .thenCompose(v -> fileManager.deleteFile("test2.txt"))
                            .thenCompose(v -> fileManager.deleteFile("test3.txt"))
                            .thenCompose(v -> fileManager.deleteFile("test4.txt"))
                            .thenRun(() -> {
                                System.out.println("Все файлы удалены");
                                System.out.println("Все операции завершены!");
                                System.out.println("Код стал намного чище и читаемее!");
                            })
                            .exceptionally(err -> {
                                System.err.println("   Ошибка очистки: " + err.getMessage());
                                return null;
                            });
                })
                .exceptionally(err -> {
                    System.err.println("Ошибка: " + err.getMessage());
                    err.printStackTrace();
                    return null;
                });

        return "Тест промисов запущен. Проверьте консоль!";
    }
}