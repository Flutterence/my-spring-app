package com.example.TestHelllo;

import com.example.TestHelllo.commands.*;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import java.io.PrintWriter;

@Command(
        name = "my-cli",
        version = "1.0.0",
        description = "CLI-приложение для лабораторной работы №17",
        mixinStandardHelpOptions = true,
        subcommands = {
                GreetCommand.class,
                InfoCommand.class,
                GenerateCommand.class,
                InitCommand.class,
                BuildCommand.class,
                DeployCommand.class,
                ProcessCommand.class,
                OsInfoCommand.class,
                OsResourcesCommand.class,
                OsNetworkCommand.class,
                OsMonitorCommand.class,
                EvBasicCommand.class,
                EvOnceCommand.class,
                EvClassCommand.class,
                EvAdvancedCommand.class,
                EvBusCommand.class

        }
)
public class CliApplication implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CliApplication())
                .setExecutionExceptionHandler((ex, cmd, parseResult) -> {
                    cmd.getErr().println("Ошибка: " + ex.getMessage());
                    return 1;
                })
                .execute(args);
        System.exit(exitCode);
    }
}