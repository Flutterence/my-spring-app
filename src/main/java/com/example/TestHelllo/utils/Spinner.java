package com.example.TestHelllo.cli.utils;

import org.fusesource.jansi.Ansi;

public class Spinner {

    private static final String[] FRAMES = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
    private volatile boolean running = false;
    private Thread thread;

    public void start(String message) {
        running = true;
        thread = new Thread(() -> {
            int i = 0;
            while (running) {
                System.out.print(Ansi.ansi().cursorToColumn(1).eraseLine().a(FRAMES[i % FRAMES.length]).a(" ").a(message));
                System.out.flush();
                i++;
                try {
                    Thread.sleep(80);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    public void stop(String finalMessage, boolean success) {
        running = false;
        try {
            if (thread != null) thread.join(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String icon = success ? "✔ " : "✖ ";
        String color = success ? "\u001B[32m" : "\u001B[31m";
        System.out.println(Ansi.ansi().cursorToColumn(1).eraseLine().a(color).a(icon).reset().a(finalMessage));
    }
}