package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.management.ManagementFactory;

@Command(name = "os-info", description = "базовая информация о системе")
public class OsInfoCommand implements Runnable {

    @Override
    public void run() {
        String osName = System.getProperty("os.name");
        String arch = System.getProperty("os.arch");
        String version = System.getProperty("os.version");
        String platform = detectPlatform(osName);
        String hostname;
        try {
            hostname = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            hostname = "неизвестно";
        }

        long uptimeSec = getUptimeSec();
        long hours = uptimeSec / 3600;
        long minutes = (uptimeSec % 3600) / 60;
        long seconds = uptimeSec % 60;

        System.out.println("Информация о системе (группа 477)");
        System.out.println("Платформа: " + platform);
        System.out.println("Тип ОС: " + osName);
        System.out.println("Архитектура: " + arch);
        System.out.println("Версия ОС: " + version);
        System.out.println("Имя хоста: " + hostname);
        System.out.println("Время работы: " + hours + " ч " + minutes + " мин " + seconds + " сек");

        switch (platform) {
            case "win32" -> System.out.println("Вы работаете в Windows");
            case "linux" -> System.out.println("Вы работаете в Linux");
            case "darwin" -> System.out.println("Вы работаете в macOS");
            default -> System.out.println("Неизвестная платформа");
        }
    }

    private long getUptimeSec() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            return (long) osBean.getClass().getMethod("getUptime").invoke(osBean);
        } catch (Exception e) {
            return 0;
        }
    }

    private String detectPlatform(String osName) {
        String lower = osName.toLowerCase();
        if (lower.contains("win")) return "win32";
        if (lower.contains("linux")) return "linux";
        if (lower.contains("mac") || lower.contains("darwin")) return "darwin";
        return "unknown";
    }
}