package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import com.example.TestHelllo.cli.utils.Output;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Command(name = "init", description = "инициализация проекта")
public class InitCommand implements Runnable {

    @Option(names = {"--name"}, description = "название проекта")
    private String name;

    @Option(names = {"--type"}, description = "тип проекта")
    private String type;

    @Option(names = {"--typescript"}, description = "использовать TypeScript")
    private boolean typescript;

    @Option(names = {"--prettier"}, description = "использовать Prettier")
    private boolean prettier;

    @Option(names = {"--git"}, description = "инициализировать Git")
    private boolean git;

    @Option(names = {"--no-interactive"}, description = "отключить интерактивный режим")
    private boolean noInteractive;

    private static final List<String> PROJECT_TYPES = Arrays.asList("web", "cli", "lib", "microservice");
    private static final List<String> TYPE_LABELS = Arrays.asList("Web-приложение", "CLI-утилита", "Библиотека", "Микросервис");

    @Override
    public void run() {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        if (noInteractive) {
            if (name == null || type == null) {
                Output.error("в неинтерактивном режиме необходимо указать --name и --type");
                System.exit(1);
            }
        } else {
            try {
                if (name == null) {
                    Output.raw("Введите название проекта: ");
                    name = reader.readLine();
                }
                if (type == null) {
                    Output.raw("Выберите тип проекта:");
                    for (int i = 0; i < TYPE_LABELS.size(); i++) {
                        Output.raw("  " + (i + 1) + ") " + TYPE_LABELS.get(i));
                    }
                    Output.raw("Введите номер (1-4): ");
                    String choice = reader.readLine();
                    int idx = Integer.parseInt(choice.trim()) - 1;
                    if (idx >= 0 && idx < PROJECT_TYPES.size()) {
                        type = PROJECT_TYPES.get(idx);
                    } else {
                        type = "cli";
                    }
                }
                if (!typescript) {
                    Output.raw("Использовать TypeScript? (y/n): ");
                    String ans = reader.readLine();
                    typescript = "y".equalsIgnoreCase(ans.trim());
                }
                if (!prettier) {
                    Output.raw("Использовать Prettier? (y/n): ");
                    String ans = reader.readLine();
                    prettier = "y".equalsIgnoreCase(ans.trim());
                }
                if (!git) {
                    Output.raw("Использовать Git? (y/n): ");
                    String ans = reader.readLine();
                    git = "y".equalsIgnoreCase(ans.trim());
                }
            } catch (IOException e) {
                Output.error("ошибка чтения ввода: " + e.getMessage());
                System.exit(1);
            }
        }

        List<String> options = new ArrayList<>();
        if (typescript) options.add("TypeScript");
        if (prettier) options.add("Prettier");

        String typeLabel = "Неизвестно";
        int typeIdx = PROJECT_TYPES.indexOf(type);
        if (typeIdx >= 0) typeLabel = TYPE_LABELS.get(typeIdx);

        Output.success("проект \"" + name + "\" успешно инициализирован!");
        Output.raw("Тип: " + typeLabel);
        if (!options.isEmpty()) {
            Output.raw("Опции: " + String.join(", ", options));
        }
        Output.raw("Git: " + (git ? "да" : "нет"));
    }
}