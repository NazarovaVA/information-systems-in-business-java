package ru.edu.pr09;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class SalesAnalyticsService {
 // Параметр и правило Варианта 2: вторичная сортировка по id (и базовый лимит 15)
 public static final int DEFAULT_LIMIT_PARAM = 15;
 public static final Comparator<Sale> TOP_SALES_COMPARATOR = Comparator
         .comparingDouble(Sale::amount).reversed()
         .thenComparing(Sale::id);

 // 1. Выборка продаж >= min, сортировка по сумме (убыв.) и id (возр.), ограничение limit
 public List<Sale> topSales(List<Sale> sales, double min, int limit) {
  validateSalesList(sales);
  if (min < 0 || Double.isNaN(min)) {
   throw new IllegalArgumentException("Минимальный порог суммы не может быть отрицательным");
  }
  if (limit <= 0) {
   throw new IllegalArgumentException("Лимит выборки должен быть больше 0");
  }
  return sales.stream()
          .filter(Objects::nonNull)
          .filter(s -> s.amount() >= min)
          .sorted(TOP_SALES_COMPARATOR)
          .limit(limit)
          .toList();
 }

 // Перегруженный метод с параметром 15 по умолчанию (Вариант 2)
 public List<Sale> topSales(List<Sale> sales, double min) {
  return topSales(sales, min, DEFAULT_LIMIT_PARAM);
 }

 // 2. Поиск максимальной продажи через Optional без изменения исходного списка
 public Optional<Sale> maxSale(List<Sale> sales) {
  validateSalesList(sales);
  return sales.stream()
          .filter(Objects::nonNull)
          .max(Comparator.comparingDouble(Sale::amount)
                  .thenComparing(Comparator.comparing(Sale::id).reversed()));
 }

 // 3. Группировка суммы продаж по менеджеру (возвращается новый Map)
 public Map<String, Double> totalsByManager(List<Sale> sales) {
  validateSalesList(sales);
  return sales.stream()
          .filter(Objects::nonNull)
          .collect(Collectors.groupingBy(
                  Sale::manager,
                  LinkedHashMap::new,
                  Collectors.summingDouble(Sale::amount)
          ));
 }

 // 4. Средняя сумма продаж по указанному региону (0.0, если продаж нет)
 public double averageByRegion(List<Sale> sales, String region) {
  validateSalesList(sales);
  if (region == null || region.isBlank()) {
   throw new IllegalArgumentException("Регион для расчёта среднего не может быть пустым");
  }
  String targetRegion = region.trim();
  return sales.stream()
          .filter(Objects::nonNull)
          .filter(s -> s.region().equalsIgnoreCase(targetRegion))
          .mapToDouble(Sale::amount)
          .average()
          .orElse(0.0);
 }

 // Вспомогательный метод чтения CSV для тестирования и запуска на данных преподавателя
 public List<Sale> loadFromCsv(Path path) throws IOException {
  if (path == null) {
   throw new IllegalArgumentException("Путь к файлу не может быть null");
  }
  List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
  if (lines.isEmpty()) {
   return List.of();
  }
  return lines.stream()
          .skip(1)
          .map(String::trim)
          .filter(line -> !line.isEmpty())
          .map(this::parseLine)
          .toList();
 }

 private Sale parseLine(String line) {
  String[] parts = line.split(";", -1);
  if (parts.length != 4) {
   throw new IllegalArgumentException("Неверный формат строки CSV: " + line);
  }
  try {
   double amount = Double.parseDouble(parts[3].trim());
   return new Sale(parts[0], parts[1], parts[2], amount);
  } catch (NumberFormatException e) {
   throw new IllegalArgumentException("Некорректная сумма в строке CSV: " + line, e);
  }
 }

 private void validateSalesList(List<Sale> sales) {
  if (sales == null) {
   throw new IllegalArgumentException("Список продаж не может быть null");
  }
 }
}

