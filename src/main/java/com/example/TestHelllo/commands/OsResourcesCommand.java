package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import java.lang.management.ManagementFactory;

@Command(name = "os-resources", description = "информация о процессоре и памяти")
public class OsResourcesCommand implements Runnable {

    @Override
    public void run() {
        int cores = Runtime.getRuntime().availableProcessors();
        String cpuModel = getCpuModel();
        double avgFreq = getCpuFrequency();
        double loadAvg = getLoadAverage();

        long totalMem = getTotalMemory();
        long freeMem = getFreeMemory();
        long usedMem = totalMem - freeMem;
        double usedPercent = (double) usedMem / totalMem * 100;
        double freePercent = (double) freeMem / totalMem * 100;

        System.out.println("Информация о процессоре");
        System.out.println("Количество логических ядер: " + cores);
        System.out.println("Модель процессора: " + cpuModel);
        if (avgFreq > 0) {
            System.out.println("Средняя частота: " + Math.round(avgFreq) + " МГц");
        } else {
            System.out.println("Средняя частота: недоступно");
        }

        System.out.println();
        System.out.println("Информация о памяти");
        System.out.println("Общий объём: " + formatGB(totalMem) + " ГБ");
        System.out.println("Свободно: " + formatGB(freeMem) + " ГБ");
        System.out.println("Использовано: " + formatGB(usedMem) + " ГБ (" +
                String.format("%.1f", usedPercent) + "%)");
        System.out.println("Группа: 477");

        System.out.println();
        System.out.println("Средняя загрузка системы");
        if (loadAvg < 0) {
            System.out.println("loadavg: недоступно на Windows");
        } else {
            System.out.printf("loadavg: %.2f (1 мин)%n", loadAvg);
        }

        System.out.println();
        if (freePercent < 20) {
            System.out.println("[WARN] Свободно менее 20% памяти");
        } else {
            System.out.println("Память в норме");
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

    private double getLoadAverage() {
        return ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage();
    }

    private String getCpuModel() {
        String id = System.getenv("PROCESSOR_IDENTIFIER");
        if (id != null && !id.isBlank()) return id.trim();
        try {
            Process p = new ProcessBuilder("wmic", "cpu", "get", "name", "/value")
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            if (out.contains("=")) return out.substring(out.indexOf("=") + 1).trim();
        } catch (Exception ignored) {}
        return "недоступно";
    }

    private double getCpuFrequency() {
        try {
            Process p = new ProcessBuilder("wmic", "cpu", "get", "maxclockspeed", "/value")
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            if (out.contains("=")) {
                return Double.parseDouble(out.substring(out.indexOf("=") + 1).trim());
            }
        } catch (Exception ignored) {}
        return -1;
    }

    private String formatGB(long bytes) {
        return String.format("%.2f", bytes / (1024.0 * 1024 * 1024));
    }
}