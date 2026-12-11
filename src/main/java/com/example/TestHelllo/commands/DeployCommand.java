package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import com.example.TestHelllo.cli.utils.Output;
import com.example.TestHelllo.cli.utils.Spinner;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Command(name = "deploy", description = "развёртывание проекта")
public class DeployCommand implements Runnable {

    @Option(names = {"--env"}, description = "окружение", defaultValue = "development")
    private String env;

    @Option(names = {"--force"}, description = "пропустить подтверждение")
    private boolean force;

    @Override
    public void run() {
        if ("production".equalsIgnoreCase(env) && !force) {
            Output.warn("вы собираетесь развернуть проект в production!");
            Output.raw("Продолжить? (y/N): ");
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            try {
                String ans = reader.readLine();
                if (!"y".equalsIgnoreCase(ans.trim())) {
                    Output.raw("развёртывание отменено");
                    return;
                }
            } catch (IOException e) {
                Output.error("ошибка чтения ввода");
                System.exit(1);
            }
        }

        Spinner spinner = new Spinner();
        spinner.start("Развёртывание в " + env + "...");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        spinner.stop("развёрнуто успешно", true);
        Output.raw("URL: https://my-app.example.com");
    }
}