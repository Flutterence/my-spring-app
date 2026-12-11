package com.example.TestHelllo.cli.utils;

import org.fusesource.jansi.Ansi;

public class ProgressBar {

    private static final int WIDTH = 25;

    public static void show(int current, int total, String label) {
        double percent = (double) current / total;
        int filled = (int) (percent * WIDTH);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < WIDTH; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        String line = String.format("%s %d%% | %d/%d", bar, (int) (percent * 100), current, total);
        System.out.print(Ansi.ansi().cursorToColumn(1).eraseLine().a(label).a(" ").a(line));
        System.out.flush();
    }

    public static void finish(String label) {
        System.out.println(Ansi.ansi().cursorToColumn(1).eraseLine().a(label));
    }
}