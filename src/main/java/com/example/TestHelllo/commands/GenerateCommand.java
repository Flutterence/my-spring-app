package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import com.example.TestHelllo.cli.utils.Output;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Command(name = "generate", description = "сгенерировать отчёт")
public class GenerateCommand implements Runnable {

    @Option(names = {"-t", "--type"}, description = "тип отчёта", defaultValue = "html")
    private String type;

    @Option(names = {"-o", "--output"}, description = "путь для сохранения", defaultValue = "./output")
    private String output;

    @Option(names = {"-f", "--force"}, description = "перезаписать существующий файл")
    private boolean force;

    @Option(names = {"--dry-run"}, description = "показать что будет сделано без выполнения")
    private boolean dryRun;

    @Option(names = {"-v", "--verbose"}, description = "подробный вывод")
    private boolean verbose;

    private static final List<String> VALID_TYPES = Arrays.asList("html", "pdf", "json", "csv");

    @Override
    public void run() {
        if (!VALID_TYPES.contains(type.toLowerCase())) {
            Output.error("недопустимый тип отчёта \"" + type + "\". Допустимые значения: html, pdf, json, csv");
            System.exit(1);
        }

        String fileName = output + "." + type;
        File file = new File(fileName);

        if (file.exists() && !force) {
            Output.error("файл " + fileName + " уже существует. Используйте --force для перезаписи");
            System.exit(1);
        }

        if (dryRun) {
            Output.dryRun("Будет сгенерирован отчёт типа: " + type);
            Output.dryRun("Файл будет сохранён в: " + fileName);
            Output.dryRun("Действия не выполнены (режим проверки)");
            return;
        }

        if (verbose) {
            Output.verbose("Запуск генерации отчёта...");
            Output.verbose("Тип отчёта: " + type);
            Output.verbose("Путь сохранения: " + fileName);
        }

        try (FileWriter fw = new FileWriter(file)) {
            fw.write("Отчёт типа " + type + "\n");
            fw.write("Группа: 477\n");
            fw.write("Студент: Жишко Глеб Валерьевич\n");
        } catch (IOException e) {
            Output.error("ошибка записи файла: " + e.getMessage());
            System.exit(1);
        }

        Output.success("отчёт успешно сгенерирован: " + fileName);
    }
}