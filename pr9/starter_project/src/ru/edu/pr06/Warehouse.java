package ru.edu.pr06;

import java.util.*;

public class Warehouse {
 private final Map<String, StockItem> items = new HashMap<>();
 private final List<StockMovement> movements = new ArrayList<>();

 public void addItem(StockItem item) {
  if (item == null) {
   throw new IllegalArgumentException("Позиция не может быть null");
  }
  if (items.containsKey(item.getCode())) {
   throw new IllegalArgumentException("Позиция с кодом " + item.getCode() + " уже существует");
  }
  items.put(item.getCode(), item.copy());
 }

 public void receive(String code, int q) {
  StockItem item = findExisting(code);
  item.increase(q);
  movements.add(new StockMovement(item.getCode(), MovementType.RECEIVE, q));
 }

 public void issue(String code, int q) {
  StockItem item = findExisting(code);
  item.decrease(q);
  movements.add(new StockMovement(item.getCode(), MovementType.ISSUE, q));
 }

 public List<StockItem> findByCategory(Category c) {
  if (c == null) {
   throw new IllegalArgumentException("Категория не может быть null");
  }
  List<StockItem> result = new ArrayList<>();
  for (StockItem item : items.values()) {
   if (item.getCategory() == c) {
    result.add(item.copy());
   }
  }
  return result;
 }

 public Map<Category, Integer> totalsByCategory() {
  Map<Category, Integer> totals = new EnumMap<>(Category.class);
  for (Category c : Category.values()) {
   totals.put(c, 0);
  }
  for (StockItem item : items.values()) {
   totals.merge(item.getCategory(), item.getQuantity(), Integer::sum);
  }
  return totals;
 }

 public Set<String> getAllCodes() {
  return new HashSet<>(items.keySet());
 }

 public List<StockMovement> getMovements() {
  return new ArrayList<>(movements);
 }

 public StockItem getItem(String code) {
  if (code == null || code.isBlank()) {
   return null;
  }
  StockItem item = items.get(code.trim());
  return item == null ? null : item.copy();
 }

 private StockItem findExisting(String code) {
  if (code == null || code.isBlank()) {
   throw new IllegalArgumentException("Код позиции не может быть пустым");
  }
  StockItem item = items.get(code.trim());
  if (item == null) {
   throw new NoSuchElementException("Позиция с кодом " + code + " не найдена");
  }
  return item;
 }
}
