package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;
import com.example.TestHelllo.cli.utils.Output;

@Command(name = "greet", description = "поприветствовать пользователя")
public class GreetCommand implements Runnable {

    @Parameters(index = "0", description = "имя пользователя")
    private String name;

    @Override
    public void run() {
        Output.raw("Привет, " + name + "! Добро пожаловать в CLI-приложение группы 477.");
    }
}