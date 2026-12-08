package com.studentmanagement.util;

import java.util.Scanner;

/** Centralized console input and validation helpers. */
public final class InputValidator {
    private InputValidator() { }

    public static String readRequired(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String value = readRequired(scanner, prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.printf("Enter a whole number between %d and %d.%n", min, max);
        }
    }

    public static double readDouble(Scanner scanner, String prompt, double min, double max) {
        while (true) {
            String value = readRequired(scanner, prompt);
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.printf("Enter a number between %.1f and %.1f.%n", min, max);
        }
    }

    public static String readValidated(Scanner scanner, String prompt,
                                       java.util.function.Predicate<String> validator, String error) {
        while (true) {
            String value = readRequired(scanner, prompt);
            if (validator.test(value)) return value;
            System.out.println(error);
        }
    }

    public static boolean confirm(Scanner scanner, String prompt) {
        while (true) {
            String answer = readRequired(scanner, prompt + " (y/n): ");
            if (answer.equalsIgnoreCase("y")) return true;
            if (answer.equalsIgnoreCase("n")) return false;
            System.out.println("Please enter y or n.");
        }
    }
}
