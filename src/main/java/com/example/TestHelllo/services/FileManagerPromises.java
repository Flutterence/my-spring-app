package com.example.TestHelllo.services;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileManagerPromises {

    private final String baseDir = "D:/Development/Java/my-spring-app-main/data-promises";

    public FileManagerPromises() {}

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(baseDir));
            System.out.println("Created directory: " + baseDir);
        } catch (IOException e) {
            System.err.println("Error creating directory: " + e.getMessage());
        }
    }

    /**
     * Создание файла (промис)
     */
    public CompletableFuture<String> createFile(String filename, String content) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                Files.writeString(filePath, content);
                return filePath.toString();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Чтение файла (промис)
     */
    public CompletableFuture<String> readFile(String filename) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                return Files.readString(filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Получение информации о файле (промис)
     */
    public CompletableFuture<FileStats> getFileStats(String filename) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                BasicFileAttributes attrs = Files.readAttributes(filePath, BasicFileAttributes.class);
                return new FileStats(
                        attrs.size(),
                        attrs.creationTime().toString(),
                        attrs.lastModifiedTime().toString(),
                        attrs.isRegularFile()
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Удаление файла (промис)
     */
    public CompletableFuture<Void> deleteFile(String filename) {
        return CompletableFuture.runAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                Files.delete(filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Список файлов (промис)
     */
    public CompletableFuture<List<String>> listFiles() {
        return CompletableFuture.supplyAsync(() -> {
            try (Stream<Path> stream = Files.list(Paths.get(baseDir))) {
                return stream
                        .filter(Files::isRegularFile)
                        .map(p -> p.getFileName().toString())
                        .collect(Collectors.toList());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Создание нескольких файлов параллельно
     */
    public CompletableFuture<List<String>> createMultipleFiles(List<Map<String, String>> files) {
        List<CompletableFuture<String>> futures = files.stream()
                .map(file -> createFile(file.get("filename"), file.get("content")))
                .collect(Collectors.toList());

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList()));
    }

    /**
     * Чтение нескольких файлов параллельно
     */
    public CompletableFuture<Map<String, String>> readMultipleFiles(List<String> filenames) {
        List<CompletableFuture<Map.Entry<String, String>>> futures = filenames.stream()
                .map(filename -> readFile(filename).thenApply(content ->
                        Map.entry(filename, content)))
                .collect(Collectors.toList());

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }
}