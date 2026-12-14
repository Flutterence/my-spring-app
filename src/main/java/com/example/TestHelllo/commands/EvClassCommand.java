package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import com.example.TestHelllo.events.EventEmitter;

@Command(name = "ev-class", description = "наследование от EventEmitter")
public class EvClassCommand implements Runnable {

    static class DatabaseConnection extends EventEmitter {
        public void connect() {
            System.out.println("[EVENT] Подключение к БД...");
            emit("connect");
        }
        public void query(String sql) {
            System.out.println("[EVENT] Выполнение запроса: " + sql);
            emit("query", sql, "50 записей");
        }
        public void close() {
            emit("close");
            System.out.println("[EVENT] Соединение закрыто");
        }
        public void simulateError() {
            emit("error", "Connection timeout");
        }
    }

    @Override
    public void run() {
        DatabaseConnection db = new DatabaseConnection();

        db.on("connect", args -> System.out.println("[EVENT] Соединение установлено"));
        db.on("query", args -> System.out.println("[EVENT] Результат: " + args[1]));
        db.on("close", args -> System.out.println("[EVENT] Закрытие соединения"));
        db.on("error", args -> System.out.println("[EVENT] Ошибка: " + args[0]));

        db.connect();
        db.query("SELECT * FROM students");
        db.query("INSERT INTO students");
        db.close();

        System.out.println("\nДемонстрация ошибки");
        db.simulateError();
    }
}