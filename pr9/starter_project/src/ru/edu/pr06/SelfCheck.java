package ru.edu.pr06;

public class SelfCheck {
    public static void main(String[] args) {
        try {
            System.out.println("Запуск SelfCheck (ПР9):");
            Main.runChecks();
            System.out.println("PASS: все проверки ПР9 пройдены");
        } catch (Throwable e) {
            System.out.println("FAIL: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
