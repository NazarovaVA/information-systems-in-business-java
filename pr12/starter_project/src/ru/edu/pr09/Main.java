package ru.edu.pr09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Запуск проверок ПР12:");
        runChecks();
    }

    public static void runChecks() throws IOException {
        SalesAnalyticsService service = new SalesAnalyticsService();

        // 1. Проверка на открытом наборе data/sample.csv
        Path samplePath = Path.of("data", "sample.csv");
        if (Files.exists(samplePath)) {
            List<Sale> sampleSales = service.loadFromCsv(samplePath);
            List<Sale> top2 = service.topSales(sampleSales, 90000, 2);
            if (top2.size() != 2 || !top2.get(0).id().equals("S3") || !top2.get(1).id().equals("S1")) {
                throw new AssertionError("Неверный результат topSales на sample.csv");
            }
            if (service.maxSale(sampleSales).map(Sale::id).orElse("").equals("S3") == false) {
                throw new AssertionError("Неверный результат maxSale на sample.csv");
            }
            System.out.println("PASS: Аналитика на data/sample.csv (topSales и maxSale) выполнена верно");
        }

        // Формируем изменяемый список для проверки неизменности исходной коллекции
        List<Sale> sales = new ArrayList<>(List.of(
                new Sale("S10", "Ivanov", "Moscow", 100000.0),
                new Sale("S02", "Petrova", "SPb", 100000.0),    // одинаковая сумма для проверки вторичной сортировки (Вариант 2)
                new Sale("S05", "Ivanov", "Moscow", 200000.0),
                new Sale("S01", "Lee", "Kazan", 50000.0)
        ));
        List<Sale> snapshot = List.copyOf(sales);

        // 2. Типовая выборка + проверка вторичной сортировки по id при равной сумме (Вариант 2)
        List<Sale> top = service.topSales(sales, 100000.0); // используется DEFAULT_LIMIT_PARAM = 15
        if (top.size() != 3
                || !top.get(0).id().equals("S05")
                || !top.get(1).id().equals("S02")   // при 100000.0 S02 идёт раньше S10 по вторичному полю id
                || !top.get(2).id().equals("S10")) {
            throw new AssertionError("Нарушен порядок вторичной сортировки по id");
        }
        if (!sales.equals(snapshot)) {
            throw new AssertionError("Исходный список sales был изменён!");
        }
        System.out.println("PASS: Вторичная сортировка по id (Вариант 2) и неизменность исходного списка соблюдены");

        // 3. Нижняя граница (точное включение min = 50000.0) и группировка по менеджеру
        List<Sale> exactMin = service.topSales(sales, 50000.0, 10);
        Map<String, Double> byManager = service.totalsByManager(sales);
        if (exactMin.size() != 4 || byManager.get("Ivanov") != 300000.0 || byManager.get("Petrova") != 100000.0) {
            throw new AssertionError();
        }
        System.out.println("PASS: Нижняя граница порога (50000.0) и агрегация totalsByManager работают верно");

        // 4. Верхняя граница (limit = 1) и среднее по региону
        List<Sale> topOne = service.topSales(sales, 0.0, 1);
        double avgMoscow = service.averageByRegion(sales, "moscow");
        if (topOne.size() != 1 || !topOne.get(0).id().equals("S05") || avgMoscow != 150000.0) {
            throw new AssertionError();
        }
        System.out.println("PASS: Верхняя граница limit=1 и averageByRegion (150000.0) выполнены верно");

        // 5. Пустой список и отсутствующий регион -> Optional.empty() и 0.0 без исключений
        if (service.maxSale(List.of()).isPresent() || service.averageByRegion(sales, "Sochi") != 0.0) {
            throw new AssertionError();
        }
        System.out.println("PASS: Пустой список (Optional.empty) и отсутствующий регион (0.0) обработаны корректно");

        // 6. Null-значения и некорректные параметры -> контролируемая ошибка IllegalArgumentException
        try {
            service.topSales(null, 100, 5);
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            System.out.println("PASS: Передача null вместо списка заблокирована");
        }

        // 7. Неверный формат данных (отрицательная сумма или нулевой limit)
        try {
            new Sale("S99", "Ivanov", "Moscow", -10.0);
            throw new AssertionError();
        } catch (IllegalArgumentException e) {
            try {
                service.topSales(sales, 100, 0);
                throw new AssertionError();
            } catch (IllegalArgumentException ex) {
                System.out.println("PASS: Отрицательная сумма продажи и нулевой limit заблокированы");
            }
        }
    }
}
