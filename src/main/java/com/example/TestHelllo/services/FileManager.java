package com.example.TestHelllo.services;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileManager {
    private final String baseDir = "D:/Development/Java/my-spring-app-main/data";
    public FileManager() {}

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(baseDir));
            System.out.println("Created directory: " + baseDir);
        } catch (IOException e) {
            System.err.println("Error creating directory: " + e.getMessage());
        }
    }

    public void createFile(String filename, String content, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            Files.writeString(filePath, content);
            callback.onComplete(null, filePath.toString());
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void readFile(String filename, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            String content = Files.readString(filePath);
            callback.onComplete(null, content);
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void getFileStats(String filename, FileStatsCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            BasicFileAttributes attrs = Files.readAttributes(filePath, BasicFileAttributes.class);
            FileStats stats = new FileStats(
                    attrs.size(),
                    attrs.creationTime().toString(),
                    attrs.lastModifiedTime().toString(),
                    attrs.isRegularFile()
            );
            callback.onComplete(null, stats);
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void deleteFile(String filename, FileCallback callback) {
        Path filePath = Paths.get(baseDir, filename);
        try {
            Files.delete(filePath);
            callback.onComplete(null, "File deleted");
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }

    public void listFiles(FileListCallback callback) {
        Path dirPath = Paths.get(baseDir);
        try (Stream<Path> stream = Files.list(dirPath)) {
            List<String> files = stream
                    .filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toList());
            callback.onComplete(null, files);
        } catch (IOException e) {
            callback.onComplete(e, null);
        }
    }
}