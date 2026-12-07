package com.example.TestHelllo.services;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class Lab14Service {

    private final String baseDir = "D:/Development/Java/my-spring-app-main/lr14_data";
    private final int variant = 8;
    private final String studentName = "Жишко Глеб Валерьевич";
    private final String group = "477";

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(Paths.get(baseDir));
            System.out.println("LR14: Created base directory: " + baseDir);
        } catch (IOException e) {
            System.err.println("LR14: Error creating base dir: " + e.getMessage());
        }
    }


    public void task1() {
        System.out.println("Создание и чтение файлов");
        Path filePath = Paths.get(baseDir, "student_" + variant + ".txt");

        String content = String.format(
                "Студент: %s\nГруппа: %s\nВариант: %d\nДата: %s\nЛюбимые фильмы:\n1. Зеленый слоник 1999\n2. Пять бутылок водки 2001\n3. Борат 2006\n4. Бивень 2014\n5. Человеческая многоножка 2009\n",
                studentName, group, variant, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );

        try {
            Files.writeString(filePath, content);
            System.out.println("Создан файл: " + filePath.getFileName());

            // Читаем и считаем строки
            List<String> lines = Files.readAllLines(filePath);
            int lineCount = lines.size();


            String finalContent = content + "Количество записей: " + lineCount + "\n";
            Files.writeString(filePath, finalContent);

            System.out.println("Содержимое файла:");
            System.out.println(finalContent);
        } catch (IOException e) {
            System.err.println("Ошибка в задании 1: " + e.getMessage());
        }
    }

    public void task2() {
        System.out.println("Работа с каталогами");
        Path projectDir = Paths.get(baseDir, "project_" + variant);

        try {
            // 1. Создаём структуру
            String[] dirs = {
                    "src/modules", "src/components", "src/utils",
                    "data/input", "data/output", "temp"
            };
            for (String dir : dirs) {
                Files.createDirectories(projectDir.resolve(dir));
            }

            Files.walk(projectDir)
                    .filter(Files::isDirectory)
                    .forEach(dir -> {
                        try {
                            Files.writeString(dir.resolve("info.txt"), "Описание папки: " + dir.getFileName() + "\n");
                        } catch (IOException e) { e.printStackTrace(); }
                    });

            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Files.walk(projectDir)
                    .filter(Files::isDirectory)
                    .forEach(dir -> {
                        try {
                            Files.writeString(dir.resolve("README.md"), "Дата создания: " + dateStr + "\n");
                        } catch (IOException e) { e.printStackTrace(); }
                    });

            System.out.println("Исходное дерево структуры:");
            printTree(projectDir, "");

            Files.move(projectDir.resolve("temp"), projectDir.resolve("data/temp"));

            Files.move(projectDir.resolve("data/output"), projectDir.resolve("data/results"));


            deleteDirectory(projectDir.resolve("data/temp"));

            System.out.println("Обновленное дерево структуры:");
            printTree(projectDir, "");

        } catch (IOException e) {
            System.err.println("Ошибка в задании 2: " + e.getMessage());
        }
    }


    public void task3() {
        System.out.println("Поиск и фильтрация файлов");
        Path scanDir = Paths.get(baseDir, "project_" + variant);

        try {
            int[] fileCount = {0};
            int[] dirCount = {0};
            long[] totalSize = {0};
            Map<String, List<Path>> extensions = new HashMap<>();
            List<Path> allFiles = new ArrayList<>();

            Files.walk(scanDir)

                    .filter(p -> !p.toString().contains("node_modules") && !p.toString().contains(".git"))
                    .forEach(p -> {
                        if (Files.isDirectory(p)) {
                            dirCount[0]++;
                        } else {
                            fileCount[0]++;
                            try {
                                long size = Files.size(p);
                                totalSize[0] += size;
                                String ext = getExtension(p);
                                extensions.computeIfAbsent(ext, k -> new ArrayList<>()).add(p);
                                allFiles.add(p);
                            } catch (IOException e) { e.printStackTrace(); }
                        }
                    });

            System.out.println("Анализ директории: " + scanDir);
            System.out.println("Общее количество папок: " + dirCount[0]);
            System.out.println("Общее количество файлов: " + fileCount[0]);
            System.out.println("Общий размер: " + formatSize(totalSize[0]));

            System.out.println("Расширения файлов:");
            extensions.forEach((ext, list) ->
                    System.out.println("  " + ext + ": " + list.size() + " файлов (" +
                            formatSize(list.stream().mapToLong(f -> { try { return Files.size(f); } catch (IOException e) { return 0; } }).sum()) + ")")
            );

            // Топ-5 самых больших
            System.out.println("самые большие файлы:");
            allFiles.stream()
                    .sorted((a, b) -> {
                        try { return Long.compare(Files.size(b), Files.size(a)); } catch (IOException e) { return 0; }
                    })
                    .limit(5)
                    .forEach(f -> {
                        try { System.out.println("  - " + f.getFileName() + " (" + formatSize(Files.size(f)) + ")"); } catch (IOException e) {}
                    });

            // Сохраняем отчёт
            String report = String.format(
                    "{\"dir\": \"%s\", \"files\": %d, \"folders\": %d, \"totalSize\": %d}",
                    scanDir, fileCount[0], dirCount[0], totalSize[0]
            );
            Files.writeString(Paths.get(baseDir, "report_" + variant + ".json"), report);
            System.out.println("Отчет сохранен: report_" + variant + ".json");

        } catch (IOException e) {
            System.err.println("Ошибка в задании 3: " + e.getMessage());
        }
    }


    public void task4() {
        System.out.println("Потоковая обработка данных");
        Path dataFile = Paths.get(baseDir, "data_" + variant + ".txt");
        Path processedFile = Paths.get(baseDir, "processed_" + variant + ".txt");
        int totalLines = 100000;

        try {

            System.out.println("Генерация файла " + totalLines + " строк...");
            try (BufferedWriter writer = Files.newBufferedWriter(dataFile)) {
                Random rand = new Random();
                for (int i = 1; i <= totalLines; i++) {
                    writer.write(i + "," + (rand.nextInt(1000) + 1) + ",Вариант " + variant);
                    writer.newLine();
                    if (i % 10000 == 0) System.out.println("  Сгенерировано: " + i + " строк");
                }
            }
            long fileSize = Files.size(dataFile);
            System.out.println(" Размер файла: " + formatSize(fileSize));


            System.out.println(" Обработка файла...");
            long sum = 0;
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;
            Map<Integer, Integer> freqMap = new HashMap<>(); // Для варианта 8
            int count = 0;

            try (Stream<String> stream = Files.lines(dataFile)) {
                Iterator<String> it = stream.iterator();
                while (it.hasNext()) {
                    String line = it.next();
                    String[] parts = line.split(",");
                    int num = Integer.parseInt(parts[1].trim());

                    sum += num;
                    if (num < min) min = num;
                    if (num > max) max = num;


                    freqMap.merge(num, 1, Integer::sum);

                    count++;
                    if (count % 10000 == 0) {
                        System.out.println("Прогресс: " + (count / 1000) + "% (" + count + " строк)");
                    }
                }
            }


            List<Map.Entry<Integer, Integer>> topFreq = freqMap.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .limit(10)
                    .collect(Collectors.toList());


            StringBuilder sb = new StringBuilder();
            sb.append("Всего строк: ").append(count).append("\n");
            sb.append("Сумма чисел: ").append(sum).append("\n");
            sb.append("Среднее значение: ").append((double) sum / count).append("\n");
            sb.append("Максимальное число: ").append(max).append("\n");
            sb.append("Минимальное число: ").append(min).append("\n");
            sb.append("Самые частые числа (Вариант 8):\n");
            for (Map.Entry<Integer, Integer> entry : topFreq) {
                sb.append("  Число ").append(entry.getKey()).append(": ").append(entry.getValue()).append(" раз\n");
            }

            Files.writeString(processedFile, sb.toString());
            System.out.println("Обработка завершена!");
            System.out.println(sb.toString());
            System.out.println("Результаты сохранены в: " + processedFile.getFileName());

        } catch (IOException e) {
            System.err.println("Ошибка в задании 4: " + e.getMessage());
        }
    }


    public void task5() {
        System.out.println("Копирование и синхронизация");
        Path sourceDir = Paths.get(baseDir, "source_" + variant);
        Path backupDir = Paths.get(baseDir, "backup_" + variant);

        try {
            // 1. Создание тестовой структуры
            Files.createDirectories(sourceDir);
            Files.createDirectories(sourceDir.resolve("sub1"));
            Files.createDirectories(sourceDir.resolve("sub2"));
            Files.createDirectories(sourceDir.resolve("sub3"));

            Random rand = new Random();

            for (int i = 1; i <= 20; i++) {
                Path file;
                if (i <= 5) file = sourceDir.resolve("sub1/file" + i + ".txt");
                else if (i <= 10) file = sourceDir.resolve("sub2/data" + i + ".json");
                else if (i <= 15) file = sourceDir.resolve("sub3/image" + i + ".jpg"); // Имитация
                else file = sourceDir.resolve("doc" + i + ".bin");

                // Размер: первые 5 файлов > 600KB, остальные маленькие
                int size = (i <= 5) ? 650000 : rand.nextInt(10000) + 100;
                byte[] data = new byte[size];
                rand.nextBytes(data);
                Files.write(file, data);
            }
            Files.writeString(sourceDir.resolve("manifest.json"), "{files: 20}");


            Files.createDirectories(backupDir);
            System.out.println("Копирование файлов...");

            Files.walk(sourceDir)
                    .filter(Files::isRegularFile)
                    .forEach(file -> {
                        try {
                            Path target = backupDir.resolve(sourceDir.relativize(file));
                            Files.createDirectories(target.getParent());

                            long size = Files.size(file);
                            boolean isLarge = size > 500 * 1024; // > 500 KB

                            if (isLarge) {
                                // ВАРИАНТ 8 (6-10): MD5 для файлов > 500KB
                                String md5 = calculateMD5(file);
                                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                                System.out.println(file.getFileName() + " (" + formatSize(size) + ") - скопировано, MD5: " + md5);
                            } else {
                                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                                System.out.println(file.getFileName() + " (" + formatSize(size) + ") - скопировано");
                            }
                        } catch (IOException e) { e.printStackTrace(); }
                    });


            System.out.println("Сравнение директорий:");
            int match = 0, changed = 0, added = 0, deleted = 0;

            try (Stream<Path> sourceStream = Files.walk(sourceDir);
                 Stream<Path> backupStream = Files.walk(backupDir)) {

                List<Path> sourceFiles = sourceStream.filter(Files::isRegularFile).collect(Collectors.toList());
                List<Path> backupFiles = backupStream.filter(Files::isRegularFile).collect(Collectors.toList());

                for (Path s : sourceFiles) {
                    Path b = backupDir.resolve(sourceDir.relativize(s));
                    if (Files.exists(b)) {
                        if (Files.size(s) == Files.size(b)) match++;
                        else changed++;
                    } else {
                        deleted++;
                    }
                }
                for (Path b : backupFiles) {
                    Path s = sourceDir.resolve(backupDir.relativize(b));
                    if (!Files.exists(s)) added++;
                }

                String report = String.format(
                        "Отчет синхронизации (Вариант %d) Совпадают: %d Изменены: %d Добавлены: %d Удалены: %d ",
                        variant, match, changed, added, deleted
                );
                Files.writeString(Paths.get(baseDir, "sync_report_" + variant + ".txt"), report);
                System.out.println(report);
                System.out.println("Отчет сохранен: sync_report_" + variant + ".txt");

            }
        } catch (IOException e) {
            System.err.println("Ошибка в задании 5: " + e.getMessage());
        }
    }


    private void printTree(Path dir, String prefix) throws IOException {
        System.out.println(prefix + (prefix.isEmpty() ? "" : "└── ") + dir.getFileName());
        if (Files.isDirectory(dir)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                for (Path entry : stream) {
                    printTree(entry, prefix + "    ");
                }
            }
        }
    }

    private void deleteDirectory(Path dir) throws IOException {
        if (Files.exists(dir)) {
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try { Files.delete(path); } catch (IOException e) { e.printStackTrace(); }
                        });
            }
        }
    }

    private String getExtension(Path p) {
        String name = p.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(dot) : "no_ext";
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " Б";
        if (size < 1024 * 1024) return (size / 1024) + " КБ";
        return (size / (1024 * 1024)) + " МБ";
    }

    private String calculateMD5(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] data = Files.readAllBytes(file);
            byte[] hash = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "error";
        }
    }
}