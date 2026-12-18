package ru.edu.pr09;

public record Sale(String id, String manager, String region, double amount) {
    public Sale {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Идентификатор продажи не может быть пустым");
        }
        if (manager == null || manager.isBlank()) {
            throw new IllegalArgumentException("Менеджер не может быть пустым");
        }
        if (region == null || region.isBlank()) {
            throw new IllegalArgumentException("Регион не может быть пустым");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Сумма продажи не может быть отрицательной или некорректной");
        }
        id = id.trim();
        manager = manager.trim();
        region = region.trim();
    }
}
