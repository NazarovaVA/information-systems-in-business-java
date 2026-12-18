package ru.edu.pr06;

import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск проверок ПР9:");
        runChecks();
    }

    public static void runChecks() {
        Warehouse w = new Warehouse();
        w.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
        w.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
        w.addItem(new StockItem("SV-01", "Server", Category.SERVER, 20));

        // 1. Корректное типовое значение
        w.receive("NB-01", 8);
        w.issue("NB-01", 5);
        if (w.getItem("NB-01").getQuantity() != 15) throw new AssertionError();
        System.out.println("PASS: Типовой приход и выдача (NB-01 остаток 15)");

        // 2. Нижняя граница (остаток обычной категории ровно 0 разрешён)
        w.issue("MN-01", 7);
        if (w.getItem("MN-01").getQuantity() != 0) throw new AssertionError();
        System.out.println("PASS: Нижняя граница остатка 0 (разрешено)");

        // 3. Верхняя граница выдачи / резерв 15 для SERVER (Вариант 2)
        w.issue("SV-01", 5);
        if (w.getItem("SV-01").getQuantity() != 15) throw new AssertionError();
        try {
            w.issue("SV-01", 1);
            throw new AssertionError();
        } catch (IllegalStateException e) {
            System.out.println("PASS: Верхняя граница выдачи SERVER (резерв 15, Вариант 2) соблюдена");
        }

        // 4. Пустое или отсутствующее значение
        try {
            w.issue("NO-CODE", 1);
            throw new AssertionError();
        } catch (NoSuchElementException e) {
            System.out.println("PASS: Операция по отсутствующему коду заблокирована");
        }

        // 5. Значение неверного формата (отрицательное количество)
        try {
            w.receive("NB-01", -5);
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Отрицательное количество прихода заблокировано");
        }

        // 6. Повтор кода и полная изоляция копий (и списка, и элементов)
        try {
            w.addItem(new StockItem("NB-01", "Duplicate", Category.COMPUTER, 1));
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Повтор инвентарного кода заблокирован");
        }

        List<StockItem> found = w.findByCategory(Category.COMPUTER);
        found.get(0).decrease(1);
        if (w.getItem("NB-01").getQuantity() != 15) throw new AssertionError();
        found.clear();
        if (w.findByCategory(Category.COMPUTER).size() != 1) throw new AssertionError();

        if (w.totalsByCategory().get(Category.SERVER) != 15
                || w.totalsByCategory().get(Category.NETWORK) != 0
                || w.getAllCodes().size() != 3
                || w.getMovements().size() != 4) {
            throw new AssertionError();
        }
        System.out.println("PASS: Защита копий коллекций и объектов, Set кодов и сводка работают корректно");
    }
}
