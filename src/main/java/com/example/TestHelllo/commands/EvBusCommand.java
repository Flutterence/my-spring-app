package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.events.EventBus;

@Command(name = "ev-bus", description = "EventBus с приоритетами и метриками")
public class EvBusCommand implements Runnable {
    @Override
    public void run() {
        EventBus bus = new EventBus();

        bus.onAny((event, args) -> System.out.println("[onAny] Событие: " + event));

        bus.on("error", args -> System.out.println("[ERROR][477] " + args[0]));

        bus.emit("greet", "Иван");
        bus.emit("info", "477");

        bus.emit("tick", 1);
        bus.emit("tick", 2);
        bus.emit("tick", 3);

        bus.emit("test", "ok");
        try {
            throw new RuntimeException("Сбой в слушателе");
        } catch (Exception e) {
            bus.emit("error", "Ошибка в слушателе test: " + e.getMessage());
        }

        System.out.println("\nМетрики");
        System.out.println(bus.getMetrics());
    }
}