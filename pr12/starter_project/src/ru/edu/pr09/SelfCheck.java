package ru.edu.pr09;

public class SelfCheck {
    public static void main(String[] args) {
        try {
            System.out.println("Запуск SelfCheck (ПР12):");
            Main.runChecks();
            System.out.println("PASS: все проверки ПР12 пройдены");
        } catch (Throwable e) {
            System.out.println("FAIL: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
