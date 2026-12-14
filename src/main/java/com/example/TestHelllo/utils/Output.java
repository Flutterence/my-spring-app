package com.example.TestHelllo.cli.utils;

import org.fusesource.jansi.Ansi;
import org.fusesource.jansi.AnsiConsole;

public class Output {

    private static final boolean isTTY = System.console() != null;

    static {
        AnsiConsole.systemInstall();
    }

    public static void success(String message) {
        System.out.println(Ansi.ansi().fgGreen().a("✔ ").reset().a(message));
    }

    public static void error(String message) {
        System.err.println(Ansi.ansi().fgRed().a("✖ ").reset().a(message));
    }

    public static void warn(String message) {
        System.err.println(Ansi.ansi().fgYellow().a("⚠ ").reset().a(message));
    }

    public static void info(String message) {
        System.out.println(Ansi.ansi().fgCyan().a("ℹ ").reset().a(message));
    }

    public static void verbose(String message) {
        System.out.println("[VERBOSE] " + message);
    }

    public static void dryRun(String message) {
        System.out.println("[DRY-RUN] " + message);
    }

    public static void raw(String message) {
        System.out.println(message);
    }

    public static void rawErr(String message) {
        System.err.println(message);
    }

    public static boolean isTTY() {
        return isTTY;
    }
}