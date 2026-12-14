package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.events.EventEmitter;

@Command(name = "ev-basic", description = "базовый EventEmitter")
public class EvBasicCommand implements Runnable {
    @Override
    public void run() {
        EventEmitter emitter = new EventEmitter();

        emitter.on("greet", args -> System.out.println("[greet] Привет, " + args[0] + "!"));
        emitter.on("info", args -> System.out.println("[info] Группа: " + args[0]));
        emitter.on("bye", args -> System.out.println("[bye] До свидания!"));

        emitter.emit("greet", "Иван");
        emitter.emit("info", "477");
        emitter.emit("bye");

        boolean unknown = emitter.emit("unknown");
        boolean greet = emitter.emit("greet", "Пётр");

        System.out.println("Событие unknown без слушателей: " + unknown);
        System.out.println("Событие greet со слушателями: " + greet);
    }
}