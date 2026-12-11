package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.cli.utils.Output;
import java.time.LocalDate;

@Command(name = "info", description = "вывести информацию о группе")
public class InfoCommand implements Runnable {

    @Override
    public void run() {
        Output.raw("Группа: 477");
        Output.raw("Студент: Жишко Глеб Валерьевич");
        Output.raw("Лабораторная работа: №17");
        Output.raw("Дата: " + LocalDate.now());
    }
}