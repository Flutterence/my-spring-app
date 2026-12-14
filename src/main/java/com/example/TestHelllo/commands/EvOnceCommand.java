package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.events.EventEmitter;
import java.util.concurrent.atomic.AtomicInteger;

@Command(name = "ev-once", description = "методы on, once и управление подписками")
public class EvOnceCommand implements Runnable {
    @Override
    public void run() {
        EventEmitter emitter = new EventEmitter();
        AtomicInteger onCount = new AtomicInteger(0);
        AtomicInteger onceCount = new AtomicInteger(0);

        emitter.on("tick", args -> {
            onCount.incrementAndGet();
            System.out.println("[tick#" + args[0] + "] on-слушатель");
        });

        emitter.once("tick", args -> {
            onceCount.incrementAndGet();
            System.out.println("[tick#" + args[0] + "] once-слушатель");
        });

        for (int i = 1; i <= 3; i++) {
            emitter.emit("tick", i);
        }

        System.out.println("on-слушатель вызван: " + onCount.get() + " раза");
        System.out.println("once-слушатель вызван: " + onceCount.get() + " раз");

        System.out.println("\nУправление подписками");
        emitter.on("test", args -> {});
        emitter.on("test", args -> {});
        emitter.on("test", args -> {});
        System.out.println("Слушателей до удаления: " + emitter.listenerCount("test"));

        emitter.removeAllListeners("test");
        System.out.println("Слушателей после removeAllListeners: " + emitter.listenerCount("test"));

        System.out.println("\nПорядок вызова");
        emitter.on("order", args -> System.out.println("1. Первый слушатель (группа 477)"));
        emitter.on("order", args -> System.out.println("2. Второй слушатель"));
        emitter.on("order", args -> System.out.println("3. Третий слушатель"));
        emitter.emit("order");
    }
}