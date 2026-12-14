package com.example.TestHelllo.commands;

import picocli.CommandLine.Command;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

@Command(name = "os-network", description = "сетевые интерфейсы и пользователь")
public class OsNetworkCommand implements Runnable {

    @Override
    public void run() {
        System.out.println("Сетевые интерфейсы");
        int total = 0;
        String mainInterface = null;
        String mainIp = null;

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) continue;
                total++;

                String mac = maskMac(ni.getHardwareAddress());
                String ipv4 = null;
                String ipv6 = null;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        if (ipv4 == null) ipv4 = addr.getHostAddress();
                    } else if (addr instanceof Inet6Address) {
                        if (ipv6 == null) ipv6 = addr.getHostAddress();
                    }
                }

                System.out.println("Интерфейс: " + ni.getName());
                System.out.println("IPv4: " + (ipv4 != null ? ipv4 : "нет"));
                if (ipv6 != null) System.out.println("IPv6: " + ipv6);
                System.out.println("MAC: " + mac);
                System.out.println("Внутренний: " + (ni.isVirtual() ? "да" : "нет"));

                if (mainInterface == null && ipv4 != null && !ipv4.startsWith("127.")) {
                    mainInterface = ni.getName();
                    mainIp = ipv4;
                }
            }
        } catch (SocketException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }

        System.out.println("Всего интерфейсов: " + total);
        if (mainInterface != null) {
            System.out.println("Основной интерфейс: " + mainInterface + " (" + mainIp + ")");
        } else {
            System.out.println("Основной интерфейс: не определён");
        }

        System.out.println();
        System.out.println("Информация о пользователе");
        String user = System.getProperty("user.name");
        String home = System.getProperty("user.home");
        String shell = System.getenv("SHELL");
        String osName = System.getProperty("os.name").toLowerCase();
        boolean isWindows = osName.contains("win");

        System.out.println("Имя пользователя: " + user);
        if (isWindows) {
            System.out.println("UID: недоступно на Windows");
            System.out.println("GID: недоступно на Windows");
            System.out.println("Оболочка: недоступно на Windows");
        } else {
            System.out.println("UID: " + getUid());
            System.out.println("GID: " + getGid());
            System.out.println("Оболочка: " + (shell != null ? shell : "недоступно"));
        }
        System.out.println("Домашняя директория: " + home);
        System.out.println("Группа: 477");

        if (isWindows) {
            System.out.println("Проверка root: не применяется на Windows");
        } else {
            System.out.println("Проверка root: " + ("root".equals(user) ? "да" : "нет"));
        }
    }

    private String maskMac(byte[] mac) {
        if (mac == null || mac.length < 6) return "недоступно";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            if (i > 0) sb.append(":");
            if (i < 3) {
                sb.append(String.format("%02X", mac[i]));
            } else {
                sb.append("**");
            }
        }
        return sb.toString();
    }

    private String getUid() {
        try {
            Process p = new ProcessBuilder("id", "-u").redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            return out.isEmpty() ? "недоступно" : out;
        } catch (Exception e) {
            return "недоступно";
        }
    }

    private String getGid() {
        try {
            Process p = new ProcessBuilder("id", "-g").redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            p.waitFor();
            return out.isEmpty() ? "недоступно" : out;
        } catch (Exception e) {
            return "недоступно";
        }
    }
}