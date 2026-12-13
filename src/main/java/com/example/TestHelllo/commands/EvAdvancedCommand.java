package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.events.EventEmitter;
import java.util.ArrayList;
import java.util.List;

@Command(name = "ev-advanced", description = "мета-события и утечка памяти")
public class EvAdvancedCommand implements Runnable {

    static class PluginManager extends EventEmitter {
        public void registerPlugin(String name) {
            emit("plugin:registered", name);
        }
        public void removePlugin(String name) {
            emit("plugin:removed", name);
        }
    }

    @Override
    public void run() {
        PluginManager pm = new PluginManager();

        pm.on("newListener", args -> System.out.println("[newListener] Добавлен слушатель: " + args[0]));
        pm.on("removeListener", args -> System.out.println("[removeListener] Удалён слушатель: " + args[0]));

        EventEmitter.EventListener logListener = args -> System.out.println("[LOG] " + args[0]);
        EventEmitter.EventListener alertListener = args -> System.out.println("[ALERT] " + args[0]);

        pm.on("log", logListener);
        pm.registerPlugin("LoggerPlugin");

        pm.on("alert", alertListener);
        pm.registerPlugin("AlertPlugin");

        pm.removeListener("log", logListener);
        pm.removePlugin("LoggerPlugin");

        System.out.println("\nДемонстрация утечки");
        EventEmitter leakEmitter = new EventEmitter();
        leakEmitter.setMaxListeners(0);
        System.out.println("Слушателей до: " + leakEmitter.listenerCount("leak"));

        for (int i = 0; i < 1000; i++) {
            leakEmitter.on("leak", args -> {});
        }
        System.out.println("Слушателей после добавления 1000: " + leakEmitter.listenerCount("leak"));

        leakEmitter.removeAllListeners("leak");
        System.out.println("Слушателей после removeAllListeners: " + leakEmitter.listenerCount("leak"));

        System.out.println("\nАсинхронные слушатели");
        EventEmitter asyncEmitter = new EventEmitter();
        asyncEmitter.on("async-event", args -> {
            System.out.println("[477] async-слушатель завершён через 100ms");
        });
        asyncEmitter.emit("async-event");
        System.out.println("[477] emit вызван (не ждёт async-слушатель)");
    }
}