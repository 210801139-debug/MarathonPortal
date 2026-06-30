package util;

import java.util.List;

public final class ConsolePrinter {
    private ConsolePrinter() {
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println(title);
        System.out.println("============================================================");
    }

    public static void printLines(List<String> lines) {
        for (String line : lines) {
            System.out.println(line);
        }
    }

    public static void printMessage(String label, String value) {
        System.out.println(label + ": " + value);
    }
}