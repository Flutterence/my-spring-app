package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import com.example.TestHelllo.cli.utils.Output;
import com.example.TestHelllo.cli.utils.Spinner;

import java.io.File;

@Command(name = "build", description = "сборка проекта")
public class BuildCommand implements Runnable {

    @Option(names = {"--config"}, description = "путь к конфигурации")
    private String config;

    @Option(names = {"--dry-run"}, description = "режим проверки")
    private boolean dryRun;

    @Override
    public void run() {
        if (config != null) {
            File f = new java.io.File(config);
            if (!f.exists()) {
                Output.error("файл конфигурации не найден: " + config);
                Output.rawErr("укажите путь через --config");
                System.exit(1);
            }
        }

        if (dryRun) {
            Output.dryRun("Будет выполнена сборка проекта");
            Output.dryRun("Результат: dist/my-app.jar");
            Output.dryRun("Действия не выполнены (режим проверки)");
            return;
        }

        Spinner spinner = new Spinner();
        spinner.start("Сборка проекта...");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        spinner.stop("сборка завершена за 1.5s", true);
        Output.raw("результат: dist/my-app.jar");
    }
}