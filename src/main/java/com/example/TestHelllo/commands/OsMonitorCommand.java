package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicBoolean;

@Command(name = "os-monitor", description = "мониторинг системы в реальном времени")
public class OsMonitorCommand implements Runnable {

    @Option(names = {"-i", "--interval"}, description = "интервал в секундах", defaultValue = "2")
    private int interval;

    @Option(names = {"-l", "--log"}, description = "файл лога", defaultValue = "monitor.log")
    private String logFile;

    private final AtomicBoolean running = new AtomicBoolean(true);
    private int warnings = 0;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void run() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> running.set(false)));

        System.out.println("Мониторинг (группа 477). Ctrl+C для выхода.");

        try {
            while (running.get()) {
                double cpu1 = getCpuLoad();
                Thread.sleep(1000);
                double cpu2 = getCpuLoad();
                double cpuUsage = ((cpu1 + cpu2) / 2) * 100;

                long totalMem = getTotalMemory();
                long freeMem = getFreeMemory();
                double memUsedPercent = (double) (totalMem - freeMem) / totalMem * 100;
                double freeGb = freeMem / (1024.0 * 1024 * 1024);

                String status = "";
                if (cpuUsage > 80) {
                    status = "  [CRIT]";
                    logAnomaly("Критическая загрузка CPU: " + String.format("%.1f", cpuUsage) + "%");
                } else if (cpuUsage > 50) {
                    status = "  [WARN]";
                    logAnomaly("Высокая загрузка CPU: " + String.format("%.1f", cpuUsage) + "%");
                } else if (memUsedPercent > 90) {
                    status = "  [WARN]";
                    logAnomaly("Мало свободной памяти: " + String.format("%.2f", freeGb) + " ГБ");
                }

                if (!status.isEmpty()) warnings++;

                System.out.print(String.format(
                        "\rCPU: %.1f%% | RAM: %.1f%% (%.2f ГБ свободно)%s   ",
                        cpuUsage, memUsedPercent, freeGb, status));
                System.out.flush();

                Thread.sleep(Math.max(0, interval * 1000L - 1000));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println();
            System.out.println("[ERROR] " + e.getMessage());
        }

        System.out.println();
        System.out.println("Мониторинг остановлен. Предупреждений: " + warnings);
    }

    private double getCpuLoad() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            return (double) osBean.getClass().getMethod("getCpuLoad").invoke(osBean);
        } catch (Exception e) {
            return 0;
        }
    }

    private long getTotalMemory() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            return (long) osBean.getClass().getMethod("getTotalMemorySize").invoke(osBean);
        } catch (Exception e) {
            return Runtime.getRuntime().totalMemory();
        }
    }

    private long getFreeMemory() {
        try {
            Object osBean = ManagementFactory.getOperatingSystemMXBean();
            return (long) osBean.getClass().getMethod("getFreeMemorySize").invoke(osBean);
        } catch (Exception e) {
            return Runtime.getRuntime().freeMemory();
        }
    }

    private void logAnomaly(String message) {
        String timestamp = LocalDateTime.now().format(fmt);
        String line = String.format("[%s][477] Предупреждение: %s%n", timestamp, message);
        try (FileWriter fw = new FileWriter(logFile, true)) {
            fw.write(line);
        } catch (IOException e) {
            System.err.println("Ошибка записи в лог: " + e.getMessage());
        }
    }
}