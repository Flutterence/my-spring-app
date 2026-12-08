package com.example.TestHelllo.services;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class HybridFileManager {

    private final String baseDir = "D:/Development/Java/my-spring-app-main/data-hybrid";

    public HybridFileManager() {}

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(baseDir));
            System.out.println("Created directory: " + baseDir);
        } catch (IOException e) {
            System.err.println("Error creating directory: " + e.getMessage());
        }
    }


    public void createFileCallback(String filename, String content, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            Files.writeString(filePath, content);
            callback.onComplete(null, filePath.toString());
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void readFileCallback(String filename, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            String content = Files.readString(filePath);
            callback.onComplete(null, content);
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void deleteFileCallback(String filename, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            Files.delete(filePath);
            callback.onComplete(null, "Deleted");
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }


    public CompletableFuture<String> createFilePromise(String filename, String content) {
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

    public CompletableFuture<String> readFilePromise(String filename) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                return Files.readString(filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public CompletableFuture<Void> deleteFilePromise(String filename) {
        return CompletableFuture.runAsync(() -> {
            try {
                Path filePath = Paths.get(baseDir, filename);
                Files.delete(filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }


    public CompletableFuture<String> createFileAsPromise(String filename, String content) {
        CompletableFuture<String> future = new CompletableFuture<>();


        createFileCallback(filename, content, (err, result) -> {
            if (err != null) {
                future.completeExceptionally(err);
            } else {
                future.complete(result);
            }
        });

        return future;
    }

    public void readFileAsCallback(String filename, FileCallback callback) {
        readFilePromise(filename)
                .thenAccept(content -> callback.onComplete(null, content))
                .exceptionally(err -> {
                    callback.onComplete(new RuntimeException(err), null);
                    return null;
                });
    }

    public CompletableFuture<String> readFileSafe(String filename) {
        return readFilePromise(filename)
                .exceptionally(err -> {
                    System.out.println("Error handled gracefully: " + err.getMessage());
                    return "[File not found or error reading]";
                });
    }

    public void readFileSafeCallback(String filename, FileCallback callback) {
        readFileCallback(filename, (err, content) -> {
            if (err != null) {
                System.out.println("Error handled gracefully: " + err.getMessage());
                callback.onComplete(null, "[File not found or error reading]");
            } else {
                callback.onComplete(null, content);
            }
        });
    }
}