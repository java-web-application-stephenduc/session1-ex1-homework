package com.stephen.code.presentation;

import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
    }

    public void printBanner() {
        System.out.println("===============================================");
        System.out.println(" Java CLI - Auto Create GitHub Repo And Push");
        System.out.println("===============================================");
    }

    public void printInfo(String message) {
        System.out.println(message);
    }

    public void printSuccess(String message) {
        System.out.println("[SUCCESS] " + message);
    }

    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public int readPositiveInteger(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            try {
                int parsed = Integer.parseInt(value);
                if (parsed > 0) {
                    return parsed;
                }
                printError("Gia tri phai lon hon 0.");
            } catch (NumberFormatException ex) {
                printError("Vui long nhap so nguyen hop le.");
            }
        }
    }

    public void pauseForExit() {
        System.out.println();
        System.out.print("Nhan Enter de thoat...");
        scanner.nextLine();
    }
}