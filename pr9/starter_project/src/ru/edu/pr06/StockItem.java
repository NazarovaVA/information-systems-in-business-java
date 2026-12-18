package ru.edu.pr06;

import java.util.Objects;

public class StockItem {
 public static final int SERVER_MIN_RESERVE = 15;

 private final String code;
 private final String name;
 private final Category category;
 private int quantity;

 public StockItem(String code, String name, Category category, int quantity) {
  if (code == null || code.isBlank()) throw new IllegalArgumentException("Код не может быть пустым");
  if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
  if (category == null) throw new IllegalArgumentException("Категория не задана");
  if (quantity < 0) throw new IllegalArgumentException("Остаток не может быть отрицательным");
  this.code = code.trim();
  this.name = name.trim();
  this.category = category;
  this.quantity = quantity;
 }

 public StockItem copy() {
  return new StockItem(code, name, category, quantity);
 }

 public void increase(int q) {
  if (q <= 0) {
   throw new IllegalArgumentException("Количество прихода должно быть больше 0");
  }
  this.quantity += q;
 }

 public void decrease(int q) {
  if (q <= 0) {
   throw new IllegalArgumentException("Количество выдачи должно быть больше 0");
  }
  int minAllowed = (this.category == Category.SERVER) ? SERVER_MIN_RESERVE : 0;
  if (this.quantity - q < minAllowed) {
   throw new IllegalStateException("Недостаточно остатка с учётом резерва (" + minAllowed + ")");
  }
  this.quantity -= q;
 }

 public String getCode() { return code; }
 public String getName() { return name; }
 public Category getCategory() { return category; }
 public int getQuantity() { return quantity; }

 @Override
 public boolean equals(Object o) {
  if (this == o) return true;
  if (!(o instanceof StockItem that)) return false;
  return Objects.equals(code, that.code);
 }

 @Override
 public int hashCode() {
  return Objects.hash(code);
 }
}
