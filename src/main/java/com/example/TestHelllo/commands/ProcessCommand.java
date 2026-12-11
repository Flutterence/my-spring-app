package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import com.example.TestHelllo.cli.utils.Output;
import com.example.TestHelllo.cli.utils.ProgressBar;
import com.example.TestHelllo.cli.utils.Spinner;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Command(name = "process", description = "обработка файлов с прогресс-баром")
public class ProcessCommand implements Runnable {

    @Parameters(description = "список файлов")
    private List<String> files;

    @Option(names = {"-o", "--output"}, description = "файл результата", defaultValue = "output.json")
    private String output;

    @Option(names = {"-v", "--verbose"}, description = "подробный вывод")
    private boolean verbose;

    @Override
    public void run() {
        if (files == null || files.isEmpty()) {
            Output.error("не указаны файлы для обработки");
            System.exit(1);
        }

        int processed = 0;
        int failed = 0;
        StringBuilder result = new StringBuilder("[\n");

        Spinner spinner = new Spinner();
        spinner.start("Обработка файлов...");

        for (int i = 0; i < files.size(); i++) {
            String file = files.get(i);
            File f = new File(file);
            ProgressBar.show(i + 1, files.size(), "Обработка:");

            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            if (f.exists()) {
                processed++;
                if (verbose) {
                    Output.rawErr("файл " + file + " обработан");
                }
                result.append("  {\"file\": \"").append(file).append("\", \"status\": \"ok\"},\n");
            } else {
                failed++;
                Output.rawErr("файл " + file + " не найден");
                result.append("  {\"file\": \"").append(file).append("\", \"status\": \"not_found\"},\n");
            }
        }

        spinner.stop("Обработка завершена", failed == 0);

        if (result.length() > 2) {
            result.setLength(result.length() - 2);
            result.append("\n}\n");
        } else {
            result.append("]\n");
        }

        try (FileWriter fw = new FileWriter(output)) {
            fw.write(result.toString());
        } catch (IOException e) {
            Output.error("ошибка записи результата: " + e.getMessage());
            System.exit(1);
        }

        Output.success("результат сохранён: " + output);

        if (failed > 0) {
            Output.warn("пропущено файлов: " + failed);
            System.exit(1);
        }
    }
}